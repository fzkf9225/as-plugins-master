package io.coderf.arklab.templates.fragment

import com.android.tools.idea.wizard.template.Category
import com.android.tools.idea.wizard.template.CheckBoxWidget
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
import io.coderf.arklab.templates.common.ScreenStateSpec
import io.coderf.arklab.templates.common.generateUiStateParameter
import io.coderf.arklab.templates.common.renderImportsKt
import io.coderf.arklab.templates.common.renderOverrideKt
import io.coderf.arklab.templates.common.saveScreenUiState
import java.io.File

val baseFragmentTemplate
    get() = template {
        name = "ArkLab｜空白 Fragment（无网络仓库）"
        description =
            "生成带 newInstance() 的空白 Fragment。页面走 ViewBinding，ViewModel 默认使用 EmptyUiState，不请求网络。" +
                "如果本页需要订阅业务字段并刷新界面，请勾选「生成同名 UiState」。" +
                "需要发网络请求请改用「网络请求 Fragment」。"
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
            help = "ViewBinding 布局名，不含 .xml"
            constraints = listOf(Constraint.LAYOUT, Constraint.UNIQUE, Constraint.NONEMPTY)
            suggest = { "fragment_${classToResource(fragmentClass.value.removeSuffix("Fragment"))}" }
        }
        val generateUiState = generateUiStateParameter()
        val packageName = defaultPackageNameParameter
        widgets(
            TextFieldWidget(fragmentClass),
            TextFieldWidget(layoutName),
            PackageNameWidget(packageName),
            CheckBoxWidget(generateUiState),
        )

        recipe = { data: TemplateData ->
            baseFragmentRecipe(
                moduleData = data as ModuleTemplateData,
                fragmentClass = fragmentClass.value,
                layoutName = layoutName.value,
                packageName = packageName.value,
                generateUiState = generateUiState.value,
            )
        }
    }

fun RecipeExecutor.baseFragmentRecipe(
    moduleData: ModuleTemplateData,
    fragmentClass: String,
    layoutName: String,
    packageName: String,
    generateUiState: Boolean,
) {
    val ctx = ModuleContext(moduleData, packageName)
    val feature = Naming.featureFromFragment(fragmentClass)
    val viewModelClass = "${feature}ViewModel"
    val bindingClass = Naming.layoutToBindingClass(layoutName)
    val fragmentPackage = ctx.pkg("fragment")
    val viewModelPackage = ctx.pkg("viewmodel")
    val statePackage = ctx.pkg("state")
    val spec = ScreenStateSpec(generateUiState, feature, statePackage)
    val ktHeader = FileHeader.kotlin()

    createDirectory(ctx.dir("fragment"))
    createDirectory(ctx.dir("viewmodel"))
    if (generateUiState) createDirectory(ctx.dir("state"))

    val fragmentFile = File(ctx.dir("fragment"), "$fragmentClass.kt")
    val viewModelFile = File(ctx.dir("viewmodel"), "$viewModelClass.kt")
    val stateFile = File(ctx.dir("state"), "${spec.uiStateClass}.kt")
    val layoutFile = File(ctx.resOut, "layout${File.separator}$layoutName.xml")

    save(
        """
package $fragmentPackage

import android.os.Bundle
import dagger.hilt.android.AndroidEntryPoint
import ${ctx.appPackage}.databinding.$bindingClass
import $viewModelPackage.$viewModelClass
import io.coderf.arklab.common.base.viewbinding.BaseVbFragment
${renderImportsKt(spec, statePackage)}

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
${renderOverrideKt(spec)}
}
""".trimIndent() + "\n",
        fragmentFile,
    )

    save(
        """
package $viewModelPackage

import dagger.hilt.android.lifecycle.HiltViewModel
import io.coderf.arklab.common.base.BaseViewModel
${spec.viewModelImport}
import javax.inject.Inject

$ktHeader
@HiltViewModel
class $viewModelClass @Inject constructor() :
    BaseViewModel<${spec.viewModelType}>(${spec.initialStateExpr})
""".trimIndent() + "\n",
        viewModelFile,
    )

    saveScreenUiState(stateFile, spec, ktHeader)
    save(Layouts.blankFrame(), layoutFile)

    open(fragmentFile)
    open(viewModelFile)
    if (generateUiState) open(stateFile)
    open(layoutFile)
}
