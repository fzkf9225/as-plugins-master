package io.coderf.arklab.templates.network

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

fun RecipeExecutor.networkActivityRecipe(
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
    val repositoryClass = "${featureName}Repository"
    val bindingClass = Naming.layoutToBindingClass(layoutName)
    val activityPackage = ctx.pkg("activity")
    val viewModelPackage = ctx.pkg("viewmodel")
    val repositoryPackage = ctx.pkg("repository")
    val statePackage = ctx.pkg("state")
    val spec = ScreenStateSpec(generateUiState, featureName, statePackage)
    val ktHeader = FileHeader.kotlin()

    createDirectory(ctx.dir("activity"))
    createDirectory(ctx.dir("viewmodel"))
    createDirectory(ctx.dir("repository"))
    if (generateUiState) createDirectory(ctx.dir("state"))

    val activityFile = File(ctx.dir("activity"), "$activityClass.kt")
    val viewModelFile = File(ctx.dir("viewmodel"), "$viewModelClass.kt")
    val repositoryFile = File(ctx.dir("repository"), "$repositoryClass.kt")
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
    saveNetworkViewModelKt(
        viewModelFile,
        viewModelPackage,
        repositoryPackage,
        viewModelClass,
        repositoryClass,
        spec,
        ktHeader,
    )
    saveNetworkRepositoryKt(repositoryFile, repositoryPackage, repositoryClass, ctx, ktHeader)
    saveScreenUiState(stateFile, spec, ktHeader)
    save(Layouts.blankFrame(), layoutFile)

    registerActivity(ctx.manifestOut, "$activityPackage.$activityClass")
    open(activityFile)
    open(viewModelFile)
    open(repositoryFile)
    if (generateUiState) open(stateFile)
    open(layoutFile)
}

fun RecipeExecutor.networkFragmentRecipe(
    moduleData: ModuleTemplateData,
    fragmentClass: String,
    layoutName: String,
    packageName: String,
    generateUiState: Boolean,
) {
    val ctx = ModuleContext(moduleData, packageName)
    val feature = Naming.featureFromFragment(fragmentClass)
    val viewModelClass = "${feature}ViewModel"
    val repositoryClass = "${feature}Repository"
    val bindingClass = Naming.layoutToBindingClass(layoutName)
    val fragmentPackage = ctx.pkg("fragment")
    val viewModelPackage = ctx.pkg("viewmodel")
    val repositoryPackage = ctx.pkg("repository")
    val statePackage = ctx.pkg("state")
    val spec = ScreenStateSpec(generateUiState, feature, statePackage)
    val ktHeader = FileHeader.kotlin()

    createDirectory(ctx.dir("fragment"))
    createDirectory(ctx.dir("viewmodel"))
    createDirectory(ctx.dir("repository"))
    if (generateUiState) createDirectory(ctx.dir("state"))

    val fragmentFile = File(ctx.dir("fragment"), "$fragmentClass.kt")
    val viewModelFile = File(ctx.dir("viewmodel"), "$viewModelClass.kt")
    val repositoryFile = File(ctx.dir("repository"), "$repositoryClass.kt")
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
    saveNetworkViewModelKt(
        viewModelFile,
        viewModelPackage,
        repositoryPackage,
        viewModelClass,
        repositoryClass,
        spec,
        ktHeader,
    )
    saveNetworkRepositoryKt(repositoryFile, repositoryPackage, repositoryClass, ctx, ktHeader)
    saveScreenUiState(stateFile, spec, ktHeader)
    save(Layouts.blankFrame(), layoutFile)

    open(fragmentFile)
    open(viewModelFile)
    open(repositoryFile)
    if (generateUiState) open(stateFile)
    open(layoutFile)
}

private fun RecipeExecutor.saveNetworkViewModelKt(
    viewModelFile: File,
    viewModelPackage: String,
    repositoryPackage: String,
    viewModelClass: String,
    repositoryClass: String,
    spec: ScreenStateSpec,
    ktHeader: String,
) {
    val successHint =
        if (spec.generateUiState) {
            """
    //     ) { data ->
    //         updateState { it.copy(/* 写入本页字段 */) }
    //     }"""
        } else {
            """
    //     ) { data ->
    //     }"""
        }
    save(
        """
package $viewModelPackage

import dagger.hilt.android.lifecycle.HiltViewModel
import io.coderf.arklab.common.base.BaseViewModel
${spec.viewModelImport}
import $repositoryPackage.$repositoryClass
import javax.inject.Inject

$ktHeader
@HiltViewModel
class $viewModelClass @Inject constructor(
    private val repository: $repositoryClass,
) : BaseViewModel<${spec.viewModelType}>(${spec.initialStateExpr}) {

    // 示例：
    // fun load(id: String) {
    //     launchRequest(flow = { repository.load(id) })$successHint
    // }
}
""".trimIndent() + "\n",
        viewModelFile,
    )
}

private fun RecipeExecutor.saveNetworkRepositoryKt(
    repositoryFile: File,
    repositoryPackage: String,
    repositoryClass: String,
    ctx: ModuleContext,
    ktHeader: String,
) {
    save(
        """
package $repositoryPackage

import io.coderf.arklab.core.network.BaseNetworkRepository
import ${ctx.appPackage}.api.ApiServiceHelper
import javax.inject.Inject

$ktHeader
class $repositoryClass @Inject constructor(
    private val api: ApiServiceHelper,
) : BaseNetworkRepository(boundApiService = api) {

    // 示例：
    // fun load(id: String): Flow<RequestResult<Xxx>> = request { api.getXxx(id) }
}
""".trimIndent() + "\n",
        repositoryFile,
    )
}
