package com.casic.otitan.templates.network

import com.android.tools.idea.wizard.template.ModuleTemplateData
import com.android.tools.idea.wizard.template.RecipeExecutor
import com.casic.otitan.templates.common.FileHeader
import com.casic.otitan.templates.common.Layouts
import com.casic.otitan.templates.common.ModuleContext
import com.casic.otitan.templates.common.Naming
import com.casic.otitan.templates.common.registerActivity
import java.io.File

fun RecipeExecutor.networkActivityRecipe(
    moduleData: ModuleTemplateData,
    activityClass: String,
    layoutName: String,
    activityTitle: String,
    packageName: String,
) {
    val ctx = ModuleContext(moduleData, packageName)
    val featureName = Naming.featureFromActivity(activityClass)
    val viewModelClass = "${featureName}ViewModel"
    val repositoryClass = "${featureName}Repository"
    val bindingClass = Naming.layoutToBindingClass(layoutName)
    val activityPackage = ctx.pkg("activity")
    val viewModelPackage = ctx.pkg("viewmodel")
    val repositoryPackage = ctx.pkg("repository")
    val ktHeader = FileHeader.kotlin()

    createDirectory(ctx.dir("activity"))
    createDirectory(ctx.dir("viewmodel"))
    createDirectory(ctx.dir("repository"))

    val activityFile = File(ctx.dir("activity"), "$activityClass.kt")
    val viewModelFile = File(ctx.dir("viewmodel"), "$viewModelClass.kt")
    val repositoryFile = File(ctx.dir("repository"), "$repositoryClass.kt")
    val layoutFile = File(ctx.resOut, "layout${File.separator}$layoutName.xml")

    save(
        """
package $activityPackage

import android.os.Bundle
import dagger.hilt.android.AndroidEntryPoint
import ${ctx.appPackage}.R
import ${ctx.appPackage}.databinding.$bindingClass
import $viewModelPackage.$viewModelClass
import com.casic.otitan.common.base.BaseActivity

$ktHeader
@AndroidEntryPoint
class $activityClass : BaseActivity<$viewModelClass, $bindingClass>() {

    override fun getLayoutId(): Int = R.layout.$layoutName

    override fun setTitleBar(): String = "$activityTitle"

    override fun initView(savedInstanceState: Bundle?) {
    }

    override fun initData(bundle: Bundle?) {
    }
}
""".trimIndent() + "\n",
        activityFile,
    )
    saveNetworkViewModelKt(viewModelFile, viewModelPackage, repositoryPackage, viewModelClass, repositoryClass, ktHeader)
    saveNetworkRepositoryKt(repositoryFile, repositoryPackage, repositoryClass, ctx, ktHeader)
    save(Layouts.blankFrame(), layoutFile)

    registerActivity(ctx.manifestOut, "$activityPackage.$activityClass")
    open(activityFile)
    open(viewModelFile)
    open(repositoryFile)
    open(layoutFile)
}

fun RecipeExecutor.networkFragmentRecipe(
    moduleData: ModuleTemplateData,
    fragmentClass: String,
    layoutName: String,
    packageName: String,
) {
    val ctx = ModuleContext(moduleData, packageName)
    val feature = Naming.featureFromFragment(fragmentClass)
    val viewModelClass = "${feature}ViewModel"
    val repositoryClass = "${feature}Repository"
    val bindingClass = Naming.layoutToBindingClass(layoutName)
    val fragmentPackage = ctx.pkg("fragment")
    val viewModelPackage = ctx.pkg("viewmodel")
    val repositoryPackage = ctx.pkg("repository")
    val ktHeader = FileHeader.kotlin()

    createDirectory(ctx.dir("fragment"))
    createDirectory(ctx.dir("viewmodel"))
    createDirectory(ctx.dir("repository"))

    val fragmentFile = File(ctx.dir("fragment"), "$fragmentClass.kt")
    val viewModelFile = File(ctx.dir("viewmodel"), "$viewModelClass.kt")
    val repositoryFile = File(ctx.dir("repository"), "$repositoryClass.kt")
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
    saveNetworkViewModelKt(viewModelFile, viewModelPackage, repositoryPackage, viewModelClass, repositoryClass, ktHeader)
    saveNetworkRepositoryKt(repositoryFile, repositoryPackage, repositoryClass, ctx, ktHeader)
    save(Layouts.blankFrame(), layoutFile)

    open(fragmentFile)
    open(viewModelFile)
    open(repositoryFile)
    open(layoutFile)
}

private fun RecipeExecutor.saveNetworkViewModelKt(
    viewModelFile: File,
    viewModelPackage: String,
    repositoryPackage: String,
    viewModelClass: String,
    repositoryClass: String,
    ktHeader: String,
) {
    save(
        """
package $viewModelPackage

import android.app.Application
import dagger.hilt.android.lifecycle.HiltViewModel
import com.casic.otitan.common.base.BaseViewModel
import $repositoryPackage.$repositoryClass
import javax.inject.Inject

$ktHeader
@HiltViewModel
class $viewModelClass @Inject constructor(
    application: Application,
    private val repository: $repositoryClass,
) : BaseViewModel(application) {

    // 示例：
    // fun load(id: String) {
    //     launchRequest(flow = { repository.load(id) }) { data ->
    //     }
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

import com.casic.otitan.core.network.BaseNetworkRepository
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
