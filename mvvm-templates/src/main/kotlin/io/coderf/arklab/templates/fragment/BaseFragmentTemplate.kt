package io.coderf.arklab.templates.fragment

import com.android.tools.idea.wizard.template.Category
import com.android.tools.idea.wizard.template.EnumWidget
import com.android.tools.idea.wizard.template.Constraint
import com.android.tools.idea.wizard.template.FormFactor
import com.android.tools.idea.wizard.template.ModuleTemplateData
import com.android.tools.idea.wizard.template.PackageNameWidget
import com.android.tools.idea.wizard.template.RecipeExecutor
import com.android.tools.idea.wizard.template.TemplateData
import com.android.tools.idea.wizard.template.TextFieldWidget
import com.android.tools.idea.wizard.template.Thumb
import com.android.tools.idea.wizard.template.WizardUiContext
import com.android.tools.idea.wizard.template.classToResource
import com.android.tools.idea.wizard.template.impl.defaultPackageNameParameter
import com.android.tools.idea.wizard.template.stringParameter
import com.android.tools.idea.wizard.template.template
import io.coderf.arklab.templates.common.FileHeader
import io.coderf.arklab.templates.common.Layouts
import io.coderf.arklab.templates.common.ModuleContext
import io.coderf.arklab.templates.common.Naming
import io.coderf.arklab.templates.common.SourceLanguage
import io.coderf.arklab.templates.common.sourceLanguageParameter
import java.io.File

val baseFragmentTemplate
    get() = template {
        name = "BaseVbFragment 空白页（ViewBinding）"
        description =
            "【推荐】BaseVbFragment（含 newInstance）+ Hilt ViewModel（无仓库）。布局走 ViewBinding。" +
                "需要网络请用 Network Fragment；需要 DataBinding 时生成后改为 BaseFragment 并包 <layout>"
        minApi = 26
        category = Category.Fragment
        formFactor = FormFactor.Mobile
        screens = listOf(WizardUiContext.FragmentGallery, WizardUiContext.MenuEntry)
        thumb = { Thumb.NoThumb }

        val fragmentClass = stringParameter {
            name = "Fragment Name"
            default = "BlankFragment"
            help = "Fragment 类名，需以 Fragment 结尾"
            constraints = listOf(Constraint.CLASS, Constraint.NONEMPTY, Constraint.UNIQUE)
        }
        val layoutName = stringParameter {
            name = "Layout Name"
            default = "fragment_blank"
            help = "ViewBinding 布局文件名（不含 .xml，无需 <layout>）"
            constraints = listOf(Constraint.LAYOUT, Constraint.UNIQUE, Constraint.NONEMPTY)
            suggest = { "fragment_${classToResource(fragmentClass.value.removeSuffix("Fragment"))}" }
        }
        val language = sourceLanguageParameter()
        val packageName = defaultPackageNameParameter
        widgets(
            TextFieldWidget(fragmentClass),
            TextFieldWidget(layoutName),
            PackageNameWidget(packageName),
            EnumWidget(language),
        )

        recipe = { data: TemplateData ->
            baseFragmentRecipe(
                moduleData = data as ModuleTemplateData,
                fragmentClass = fragmentClass.value,
                layoutName = layoutName.value,
                packageName = packageName.value,
                language = language.value,
            )
        }
    }

fun RecipeExecutor.baseFragmentRecipe(
    moduleData: ModuleTemplateData,
    fragmentClass: String,
    layoutName: String,
    packageName: String,
    language: SourceLanguage,
) {
    val ctx = ModuleContext(moduleData, packageName)
    val feature = Naming.featureFromFragment(fragmentClass)
    val viewModelClass = "${feature}ViewModel"
    val bindingClass = Naming.layoutToBindingClass(layoutName)
    val fragmentPackage = ctx.pkg("fragment")
    val viewModelPackage = ctx.pkg("viewmodel")
    val ext = if (language == SourceLanguage.KOTLIN) "kt" else "java"

    createDirectory(ctx.dir("fragment"))
    createDirectory(ctx.dir("viewmodel"))

    val fragmentFile = File(ctx.dir("fragment"), "$fragmentClass.$ext")
    val viewModelFile = File(ctx.dir("viewmodel"), "$viewModelClass.$ext")
    val layoutFile = File(ctx.resOut, "layout${File.separator}$layoutName.xml")

    if (language == SourceLanguage.KOTLIN) {
        val ktHeader = FileHeader.kotlin()
        save(
            """
package $fragmentPackage

import android.os.Bundle
import dagger.hilt.android.AndroidEntryPoint
import ${ctx.appPackage}.databinding.$bindingClass
import $viewModelPackage.$viewModelClass
import io.coderf.arklab.common.base.viewbinding.BaseVbFragment

$ktHeader
@AndroidEntryPoint
class $fragmentClass : BaseVbFragment<$viewModelClass, $bindingClass>() {

    companion object {
        @JvmStatic
        fun newInstance(): $fragmentClass {
            val args = Bundle()
            return $fragmentClass().apply { arguments = args }
        }
    }

    override fun initView(savedInstanceState: Bundle?) {
    }

    override fun initData(bundle: Bundle?) {
    }
}
""".trimIndent() + "\n",
            fragmentFile,
        )

        save(
            """
package $viewModelPackage

import android.app.Application
import dagger.hilt.android.lifecycle.HiltViewModel
import io.coderf.arklab.common.base.BaseViewModel
import javax.inject.Inject

$ktHeader
@HiltViewModel
class $viewModelClass @Inject constructor(
    application: Application,
) : BaseViewModel(application)
""".trimIndent() + "\n",
            viewModelFile,
        )
    } else {
        val header = FileHeader.java()
        save(
            """
package $fragmentPackage;

import android.os.Bundle;

import dagger.hilt.android.AndroidEntryPoint;
import ${ctx.appPackage}.databinding.$bindingClass;
import $viewModelPackage.$viewModelClass;
import io.coderf.arklab.common.base.viewbinding.BaseVbFragment;

$header
@AndroidEntryPoint
public class $fragmentClass extends BaseVbFragment<$viewModelClass, $bindingClass> {

    public static $fragmentClass newInstance() {
        Bundle args = new Bundle();
        $fragmentClass fragment = new $fragmentClass();
        fragment.setArguments(args);
        return fragment;
    }

    @Override
    protected void initView(Bundle savedInstanceState) {
    }

    @Override
    protected void initData(Bundle bundle) {
    }
}
""".trimIndent() + "\n",
            fragmentFile,
        )

        save(
            """
package $viewModelPackage;

import android.app.Application;

import androidx.annotation.NonNull;

import javax.inject.Inject;

import dagger.hilt.android.lifecycle.HiltViewModel;
import io.coderf.arklab.common.base.BaseViewModel;

$header
@HiltViewModel
public class $viewModelClass extends BaseViewModel {

    @Inject
    public $viewModelClass(@NonNull Application application) {
        super(application);
    }
}
""".trimIndent() + "\n",
            viewModelFile,
        )
    }

    save(Layouts.blankFrame(), layoutFile)

    open(fragmentFile)
    open(viewModelFile)
    open(layoutFile)
}
