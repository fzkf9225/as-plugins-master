package io.coderf.arklab.templates.basemvvm

import com.android.tools.idea.wizard.template.ModuleTemplateData
import com.android.tools.idea.wizard.template.RecipeExecutor
import io.coderf.arklab.templates.common.FileHeader
import io.coderf.arklab.templates.common.Layouts
import io.coderf.arklab.templates.common.ModuleContext
import io.coderf.arklab.templates.common.Naming
import io.coderf.arklab.templates.common.ScreenStateSpec
import io.coderf.arklab.templates.common.registerActivity
import io.coderf.arklab.templates.common.renderImportsKt
import io.coderf.arklab.templates.common.renderOverrideKt
import io.coderf.arklab.templates.common.saveScreenUiState
import java.io.File

fun RecipeExecutor.baseMvvmActivityRecipe(
    moduleData: ModuleTemplateData,
    activityClass: String,
    layoutName: String,
    activityTitle: String,
    packageName: String,
    generateUiState: Boolean,
) {
    val ctx = ModuleContext(moduleData, packageName)
    val featureName = Naming.featureFromActivity(activityClass)
    val viewModelClass = "${featureName}ViewModel"
    val bindingClass = Naming.layoutToBindingClass(layoutName)
    val activityPackage = ctx.pkg("activity")
    val viewModelPackage = ctx.pkg("viewmodel")
    val statePackage = ctx.pkg("state")
    val spec = ScreenStateSpec(generateUiState, featureName, statePackage)
    val ktHeader = FileHeader.kotlin()

    createDirectory(ctx.dir("activity"))
    createDirectory(ctx.dir("viewmodel"))
    if (generateUiState) createDirectory(ctx.dir("state"))

    val activityFile = File(ctx.dir("activity"), "$activityClass.kt")
    val viewModelFile = File(ctx.dir("viewmodel"), "$viewModelClass.kt")
    val stateFile = File(ctx.dir("state"), "${spec.uiStateClass}.kt")
    val layoutFile = File(ctx.resOut, "layout${File.separator}$layoutName.xml")

    save(
        """
package $activityPackage

import android.os.Bundle
import dagger.hilt.android.AndroidEntryPoint
import ${ctx.appPackage}.databinding.$bindingClass
import $viewModelPackage.$viewModelClass
import io.coderf.arklab.common.base.viewbinding.BaseVbActivity
${renderImportsKt(spec, statePackage)}

$ktHeader
@AndroidEntryPoint
class $activityClass : BaseVbActivity<$viewModelClass, $bindingClass>() {

    override fun setTitleBar(): String = "$activityTitle"

    override fun initView(savedInstanceState: Bundle?) {
    }

    override fun initData(bundle: Bundle?) {
    }
${renderOverrideKt(spec)}
}
""".trimIndent() + "\n",
        activityFile,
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

    registerActivity(ctx.manifestOut, "$activityPackage.$activityClass")
    open(activityFile)
    open(viewModelFile)
    if (generateUiState) open(stateFile)
    open(layoutFile)
}
