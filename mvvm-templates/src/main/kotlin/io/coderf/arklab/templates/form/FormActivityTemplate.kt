package io.coderf.arklab.templates.form

import com.android.tools.idea.wizard.template.Category
import com.android.tools.idea.wizard.template.EnumWidget
import com.android.tools.idea.wizard.template.Constraint
import com.android.tools.idea.wizard.template.FormFactor
import com.android.tools.idea.wizard.template.ModuleTemplateData
import com.android.tools.idea.wizard.template.PackageNameWidget
import com.android.tools.idea.wizard.template.TemplateData
import com.android.tools.idea.wizard.template.TextFieldWidget
import com.android.tools.idea.wizard.template.Thumb
import com.android.tools.idea.wizard.template.WizardUiContext
import com.android.tools.idea.wizard.template.activityToLayout
import com.android.tools.idea.wizard.template.impl.defaultPackageNameParameter
import com.android.tools.idea.wizard.template.stringParameter
import com.android.tools.idea.wizard.template.template
import io.coderf.arklab.templates.common.FileHeader
import io.coderf.arklab.templates.common.Layouts
import io.coderf.arklab.templates.common.ModuleContext
import io.coderf.arklab.templates.common.Naming
import io.coderf.arklab.templates.common.SourceLanguage
import io.coderf.arklab.templates.common.registerActivity
import io.coderf.arklab.templates.common.sourceLanguageParameter
import java.io.File

val formActivityTemplate
    get() = template {
        name = "表单 Activity（BaseVb + BaseNetworkRepository）"
        description =
            "表单页 BaseVbActivity + ScrollView + CornerButton + BaseNetworkRepository。" +
                "布局走 ViewBinding；表单项若要用 @{} / <variable>，生成后改为 BaseActivity 并包 <layout>"
        minApi = 26
        category = Category.Activity
        formFactor = FormFactor.Mobile
        screens = listOf(WizardUiContext.ActivityGallery, WizardUiContext.MenuEntry)
        thumb = { Thumb.NoThumb }

        val activityClass = stringParameter {
            name = "Activity Name"
            default = "FormActivity"
            constraints = listOf(Constraint.CLASS, Constraint.ACTIVITY, Constraint.NONEMPTY)
        }
        val layoutName = stringParameter {
            name = "Layout Name"
            default = "activity_form"
            help = "ViewBinding 布局文件名（不含 .xml）"
            constraints = listOf(Constraint.LAYOUT, Constraint.UNIQUE, Constraint.NONEMPTY)
            suggest = { activityToLayout(activityClass.value) }
        }
        val activityTitle = stringParameter {
            name = "Title Bar"
            default = "表单"
            constraints = listOf(Constraint.NONEMPTY)
            suggest = { Naming.featureFromActivity(activityClass.value) }
        }
        val language = sourceLanguageParameter()
        val packageName = defaultPackageNameParameter
        widgets(
            TextFieldWidget(activityClass),
            TextFieldWidget(layoutName),
            TextFieldWidget(activityTitle),
            PackageNameWidget(packageName),
            EnumWidget(language),
        )

        recipe = { data: TemplateData ->
            formActivityRecipe(
                moduleData = data as ModuleTemplateData,
                activityClass = activityClass.value,
                layoutName = layoutName.value,
                activityTitle = activityTitle.value,
                packageName = packageName.value,
                language = language.value,
            )
        }
    }

fun com.android.tools.idea.wizard.template.RecipeExecutor.formActivityRecipe(
    moduleData: ModuleTemplateData,
    activityClass: String,
    layoutName: String,
    activityTitle: String,
    packageName: String,
    language: SourceLanguage,
) {
    val ctx = ModuleContext(moduleData, packageName)
    val feature = Naming.featureFromActivity(activityClass)
    val viewModelClass = "${feature}ViewModel"
    val repositoryClass = "${feature}Repository"
    val bindingClass = Naming.layoutToBindingClass(layoutName)
    val activityPackage = ctx.pkg("activity")
    val viewModelPackage = ctx.pkg("viewmodel")
    val repositoryPackage = ctx.pkg("repository")
    val ext = if (language == SourceLanguage.KOTLIN) "kt" else "java"

    createDirectory(ctx.dir("activity"))
    createDirectory(ctx.dir("viewmodel"))
    createDirectory(ctx.dir("repository"))

    val activityFile = File(ctx.dir("activity"), "$activityClass.$ext")
    val viewModelFile = File(ctx.dir("viewmodel"), "$viewModelClass.$ext")
    val repositoryFile = File(ctx.dir("repository"), "$repositoryClass.$ext")
    val layoutFile = File(ctx.resOut, "layout${File.separator}$layoutName.xml")

    if (language == SourceLanguage.KOTLIN) {
        val ktHeader = FileHeader.kotlin()
        save(
            """
package $activityPackage

import android.os.Bundle
import dagger.hilt.android.AndroidEntryPoint
import ${ctx.appPackage}.databinding.$bindingClass
import $viewModelPackage.$viewModelClass
import io.coderf.arklab.common.base.viewbinding.BaseVbActivity

$ktHeader
@AndroidEntryPoint
class $activityClass : BaseVbActivity<$viewModelClass, $bindingClass>() {

    override fun setTitleBar(): String = "$activityTitle"

    override fun initView(savedInstanceState: Bundle?) {
        binding.verifySubmit.setOnClickListener {
        }
    }

    override fun initData(bundle: Bundle?) {
    }
}
""".trimIndent() + "\n",
            activityFile,
        )

        save(
            """
package $viewModelPackage

import android.app.Application
import dagger.hilt.android.lifecycle.HiltViewModel
import io.coderf.arklab.common.base.BaseViewModel
import $repositoryPackage.$repositoryClass
import javax.inject.Inject

$ktHeader
@HiltViewModel
class $viewModelClass @Inject constructor(
    application: Application,
    private val repository: $repositoryClass,
) : BaseViewModel(application) {

    // fun submit() {
    //     launchRequest(flow = { repository.submit(...) }) { }
    // }
}
""".trimIndent() + "\n",
            viewModelFile,
        )

        save(
            """
package $repositoryPackage

import io.coderf.arklab.core.network.BaseNetworkRepository
import ${ctx.appPackage}.api.ApiServiceHelper
import javax.inject.Inject

$ktHeader
class $repositoryClass @Inject constructor(
    private val api: ApiServiceHelper,
) : BaseNetworkRepository(boundApiService = api)
""".trimIndent() + "\n",
            repositoryFile,
        )
    } else {
        val header = FileHeader.java()
        save(
            """
package $activityPackage;

import android.os.Bundle;

import dagger.hilt.android.AndroidEntryPoint;
import ${ctx.appPackage}.databinding.$bindingClass;
import $viewModelPackage.$viewModelClass;
import io.coderf.arklab.common.base.viewbinding.BaseVbActivity;

$header
@AndroidEntryPoint
public class $activityClass extends BaseVbActivity<$viewModelClass, $bindingClass> {

    @Override
    public String setTitleBar() {
        return "$activityTitle";
    }

    @Override
    public void initView(Bundle savedInstanceState) {
        binding.verifySubmit.setOnClickListener(v -> {
        });
    }

    @Override
    public void initData(Bundle bundle) {
    }
}
""".trimIndent() + "\n",
            activityFile,
        )

        save(
            """
package $viewModelPackage;

import android.app.Application;

import androidx.annotation.NonNull;

import javax.inject.Inject;

import dagger.hilt.android.lifecycle.HiltViewModel;
import io.coderf.arklab.common.base.BaseViewModel;
import $repositoryPackage.$repositoryClass;

$header
@HiltViewModel
public class $viewModelClass extends BaseViewModel {

    private final $repositoryClass repository;

    @Inject
    public $viewModelClass(@NonNull Application application, $repositoryClass repository) {
        super(application);
        this.repository = repository;
    }
}
""".trimIndent() + "\n",
            viewModelFile,
        )

        save(
            """
package $repositoryPackage;

import javax.inject.Inject;

import io.coderf.arklab.common.impl.DefaultExceptionConverter;
import io.coderf.arklab.core.network.BaseNetworkRepository;
import ${ctx.appPackage}.api.ApiServiceHelper;

$header
public class $repositoryClass extends BaseNetworkRepository {

    private final ApiServiceHelper api;

    @Inject
    public $repositoryClass(ApiServiceHelper api) {
        // Kotlin 默认参数对 Java 不可见，需显式传 tokenRefresher / exceptionConverter
        super(api, null, new DefaultExceptionConverter());
        this.api = api;
    }
}
""".trimIndent() + "\n",
            repositoryFile,
        )
    }

    save(Layouts.formScaffold(activityClass), layoutFile)

    registerActivity(ctx.manifestOut, "$activityPackage.$activityClass")
    open(activityFile)
    open(viewModelFile)
    open(repositoryFile)
    open(layoutFile)
}
