package com.casic.otitan.templates.fragment

import com.android.tools.idea.wizard.template.Category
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
import com.casic.otitan.templates.common.FileHeader
import com.casic.otitan.templates.common.Layouts
import com.casic.otitan.templates.common.ModuleContext
import com.casic.otitan.templates.common.Naming
import java.io.File

val baseFragmentTemplate
    get() = template {
        name = "架构｜空白 Fragment（无网络仓库）"
        description =
            "生成带 newInstance() 的空白 Fragment。页面继承 BaseFragment，布局走 DataBinding，ViewModel 继承 BaseViewModel，不请求网络。" +
                "需要发网络请求请改用「架构｜网络请求 Fragment」。"
        minApi = 26
        category = Category.Fragment
        formFactor = FormFactor.Mobile
        screens = listOf(WizardUiContext.FragmentGallery, WizardUiContext.MenuEntry)
        thumb = { Thumb.NoThumb }

        val fragmentClass = stringParameter {
            name = "Fragment 类名"
            default = "BlankFragment"
            help = "新建 Fragment 的类名，需以 Fragment 结尾"
            constraints = listOf(Constraint.CLASS, Constraint.NONEMPTY, Constraint.UNIQUE)
        }
        val layoutName = stringParameter {
            name = "布局文件名"
            default = "fragment_blank"
            help = "DataBinding 布局名，不含 .xml"
            constraints = listOf(Constraint.LAYOUT, Constraint.UNIQUE, Constraint.NONEMPTY)
            suggest = { "fragment_${classToResource(fragmentClass.value.removeSuffix("Fragment"))}" }
        }
        val packageName = defaultPackageNameParameter
        widgets(
            TextFieldWidget(fragmentClass),
            TextFieldWidget(layoutName),
            PackageNameWidget(packageName),
        )

        recipe = { data: TemplateData ->
            baseFragmentRecipe(
                moduleData = data as ModuleTemplateData,
                fragmentClass = fragmentClass.value,
                layoutName = layoutName.value,
                packageName = packageName.value,
            )
        }
    }

fun RecipeExecutor.baseFragmentRecipe(
    moduleData: ModuleTemplateData,
    fragmentClass: String,
    layoutName: String,
    packageName: String,
) {
    val ctx = ModuleContext(moduleData, packageName)
    val feature = Naming.featureFromFragment(fragmentClass)
    val viewModelClass = "${feature}ViewModel"
    val bindingClass = Naming.layoutToBindingClass(layoutName)
    val fragmentPackage = ctx.pkg("fragment")
    val viewModelPackage = ctx.pkg("viewmodel")
    val ktHeader = FileHeader.kotlin()

    createDirectory(ctx.dir("fragment"))
    createDirectory(ctx.dir("viewmodel"))

    val fragmentFile = File(ctx.dir("fragment"), "$fragmentClass.kt")
    val viewModelFile = File(ctx.dir("viewmodel"), "$viewModelClass.kt")
    val layoutFile = File(ctx.resOut, "layout${File.separator}$layoutName.xml")

    save(
        """
package $fragmentPackage

import android.os.Bundle
import dagger.hilt.android.AndroidEntryPoint
import ${ctx.appPackage}.R
import ${ctx.appPackage}.databinding.$bindingClass
import $viewModelPackage.$viewModelClass
import com.casic.otitan.common.base.BaseFragment

$ktHeader
@AndroidEntryPoint
class $fragmentClass : BaseFragment<$viewModelClass, $bindingClass>() {

    companion object {
        @JvmStatic
        fun newInstance(): $fragmentClass {
            val args = Bundle()
            return $fragmentClass().apply { arguments = args }
        }
    }

    override fun getLayoutId(): Int = R.layout.$layoutName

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
import com.casic.otitan.common.base.BaseViewModel
import javax.inject.Inject

$ktHeader
@HiltViewModel
class $viewModelClass @Inject constructor(
    application: Application,
) : BaseViewModel(application)
""".trimIndent() + "\n",
        viewModelFile,
    )

    save(Layouts.blankFrame(), layoutFile)

    open(fragmentFile)
    open(viewModelFile)
    open(layoutFile)
}
