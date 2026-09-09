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
import io.coderf.arklab.templates.common.ModuleContext
import io.coderf.arklab.templates.common.Naming
import io.coderf.arklab.templates.common.SourceLanguage
import io.coderf.arklab.templates.common.registerActivity
import io.coderf.arklab.templates.common.sourceLanguageParameter
import java.io.File

val formActivityTemplate
    get() = template {
        name = "表单 Activity（旧版 BaseRepository）"
        description =
            "【旧版】表单页 Activity + ScrollView + CornerButton + BaseRepository。新项目请用 表单 Activity（新版 BaseNetworkRepository）"
        minApi = 24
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
                useNetworkRepository = false,
            )
        }
    }

val networkFormActivityTemplate
    get() = template {
        name = "表单 Activity（新版 BaseNetworkRepository）"
        description =
            "【新版】表单页 Activity + ScrollView + CornerButton + BaseNetworkRepository。可选择 Kotlin / Java，同一模板内不混用语言"
        minApi = 24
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
                useNetworkRepository = true,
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
    useNetworkRepository: Boolean = false,
) {
    val ctx = ModuleContext(moduleData, packageName)
    val feature = Naming.featureFromActivity(activityClass)
    val viewModelClass = "${feature}ViewModel"
    val repositoryClass = "${feature}RepositoryImpl"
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
        save(
            """
package $activityPackage

import android.os.Bundle
import dagger.hilt.android.AndroidEntryPoint
import ${ctx.appPackage}.R
import ${ctx.appPackage}.databinding.$bindingClass
import $viewModelPackage.$viewModelClass
import io.coderf.arklab.common.base.BaseActivity

${FileHeader.kotlin()}
@AndroidEntryPoint
class $activityClass : BaseActivity<$viewModelClass, $bindingClass>() {

    override fun getLayoutId(): Int = R.layout.$layoutName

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

        if (useNetworkRepository) {
            save(
                """
package $viewModelPackage

import android.app.Application
import dagger.hilt.android.lifecycle.HiltViewModel
import io.coderf.arklab.common.base.BaseView
import io.coderf.arklab.common.base.BaseViewModel
import ${ctx.appPackage}.api.ApiServiceHelper
import $repositoryPackage.$repositoryClass
import javax.inject.Inject

${FileHeader.kotlin()}
@HiltViewModel
class $viewModelClass @Inject constructor(
    application: Application,
    private val apiServiceHelper: ApiServiceHelper
) : BaseViewModel<$repositoryClass, BaseView>(application) {

    override fun createRepository(): $repositoryClass = $repositoryClass(apiServiceHelper)
}
""".trimIndent() + "\n",
                viewModelFile,
            )

            save(
                """
package $repositoryPackage

import io.coderf.arklab.common.base.BaseView
import io.coderf.arklab.core.network.BaseNetworkRepository
import ${ctx.appPackage}.api.ApiServiceHelper

${FileHeader.kotlin()}
class $repositoryClass(
    private val api: ApiServiceHelper
) : BaseNetworkRepository<BaseView>(boundApiService = api)
""".trimIndent() + "\n",
                repositoryFile,
            )
        } else {
            save(
                """
package $viewModelPackage

import android.app.Application
import dagger.hilt.android.lifecycle.HiltViewModel
import io.coderf.arklab.common.base.BaseView
import io.coderf.arklab.common.base.BaseViewModel
import $repositoryPackage.$repositoryClass
import javax.inject.Inject

${FileHeader.kotlin()}
@HiltViewModel
class $viewModelClass @Inject constructor(application: Application) :
    BaseViewModel<$repositoryClass, BaseView>() {

    override fun createRepository(): $repositoryClass = $repositoryClass(baseView)
}
""".trimIndent() + "\n",
                viewModelFile,
            )

            save(
                """
package $repositoryPackage

import io.coderf.arklab.common.base.BaseRepository
import io.coderf.arklab.common.base.BaseView

${FileHeader.kotlin()}
class $repositoryClass(baseView: BaseView) : BaseRepository<BaseView>(baseView)
""".trimIndent() + "\n",
                repositoryFile,
            )
        }
    } else {
        val header = FileHeader.java()
        save(
            """
package $activityPackage;

import android.os.Bundle;

import dagger.hilt.android.AndroidEntryPoint;
import ${ctx.appPackage}.R;
import ${ctx.appPackage}.databinding.$bindingClass;
import $viewModelPackage.$viewModelClass;
import io.coderf.arklab.common.base.BaseActivity;

$header
@AndroidEntryPoint
public class $activityClass extends BaseActivity<$viewModelClass, $bindingClass> {

    @Override
    protected int getLayoutId() {
        return R.layout.$layoutName;
    }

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

        if (useNetworkRepository) {
            save(
            """
package $viewModelPackage;

import android.app.Application;

import androidx.annotation.NonNull;

import javax.inject.Inject;

import dagger.hilt.android.lifecycle.HiltViewModel;
import io.coderf.arklab.common.base.BaseView;
import io.coderf.arklab.common.base.BaseViewModel;
import ${ctx.appPackage}.api.ApiServiceHelper;
import $repositoryPackage.$repositoryClass;

$header
@HiltViewModel
public class $viewModelClass extends BaseViewModel<$repositoryClass, BaseView> {

    private final ApiServiceHelper apiServiceHelper;

    @Inject
    public $viewModelClass(@NonNull Application application, ApiServiceHelper apiServiceHelper) {
        super(application);
        this.apiServiceHelper = apiServiceHelper;
    }

    @Override
    protected $repositoryClass createRepository() {
        return new $repositoryClass(apiServiceHelper);
    }
}
""".trimIndent() + "\n",
            viewModelFile,
        )

        save(
            """
package $repositoryPackage;

import io.coderf.arklab.common.base.BaseView;
import io.coderf.arklab.core.network.BaseNetworkRepository;
import io.coderf.arklab.core.request.NoOpRequestUi;
import ${ctx.appPackage}.api.ApiServiceHelper;

$header
public class $repositoryClass extends BaseNetworkRepository<BaseView> {

    private final ApiServiceHelper api;

    public $repositoryClass(ApiServiceHelper api) {
        super(NoOpRequestUi.INSTANCE, null, api);
        this.api = api;
    }
}
""".trimIndent() + "\n",
            repositoryFile,
        )
    } else {
        save(
            """
package $viewModelPackage;

import android.app.Application;

import androidx.annotation.NonNull;

import javax.inject.Inject;

import dagger.hilt.android.lifecycle.HiltViewModel;
import io.coderf.arklab.common.base.BaseView;
import io.coderf.arklab.common.base.BaseViewModel;
import $repositoryPackage.$repositoryClass;

$header
@HiltViewModel
public class $viewModelClass extends BaseViewModel<$repositoryClass, BaseView> {

    @Inject
    public $viewModelClass(@NonNull Application application) {
        super(application);
    }

    @Override
    protected $repositoryClass createRepository() {
        return new $repositoryClass(baseView);
    }
}
""".trimIndent() + "\n",
            viewModelFile,
        )

        save(
            """
package $repositoryPackage;

import io.coderf.arklab.common.base.BaseRepository;
import io.coderf.arklab.common.base.BaseView;

$header
public class $repositoryClass extends BaseRepository<BaseView> {

    public $repositoryClass(BaseView baseView) {
        super(baseView);
    }
}
""".trimIndent() + "\n",
            repositoryFile,
        )
    }
    }

    save(
        """
<?xml version="1.0" encoding="utf-8"?>
<layout xmlns:android="http://schemas.android.com/apk/res/android"
    xmlns:app="http://schemas.android.com/apk/res-auto"
    xmlns:tools="http://schemas.android.com/tools">

    <data>
    </data>

    <androidx.constraintlayout.widget.ConstraintLayout
        android:layout_width="match_parent"
        android:layout_height="match_parent"
        android:background="@color/default_background"
        tools:context=".activity.$activityClass">

        <ScrollView
            android:id="@+id/scroll_view"
            android:layout_width="0dp"
            android:layout_height="0dp"
            android:background="@color/white"
            app:layout_constraintBottom_toTopOf="@+id/verify_submit"
            app:layout_constraintEnd_toEndOf="parent"
            app:layout_constraintStart_toStartOf="parent"
            app:layout_constraintTop_toTopOf="parent"
            app:layout_constraintVertical_weight="1">

            <androidx.constraintlayout.widget.ConstraintLayout
                android:layout_width="match_parent"
                android:layout_height="wrap_content" />
        </ScrollView>

        <io.coderf.arklab.common.widget.customview.CornerButton
            android:id="@+id/verify_submit"
            android:layout_width="match_parent"
            android:layout_height="@dimen/height_xxxl"
            android:gravity="center"
            android:text="提交"
            android:textColor="@color/white"
            android:textSize="@dimen/font_size_xxl"
            app:bgColor="@color/themeColor"
            app:radius="0dp"
            app:strokeWidth="0dp"
            app:layout_constraintBottom_toBottomOf="parent"
            app:layout_constraintTop_toBottomOf="@+id/scroll_view" />
    </androidx.constraintlayout.widget.ConstraintLayout>
</layout>
""".trimIndent() + "\n",
        layoutFile,
    )

    registerActivity(ctx.manifestOut, "$activityPackage.$activityClass")
    open(activityFile)
    open(viewModelFile)
    open(repositoryFile)
    open(layoutFile)
}
