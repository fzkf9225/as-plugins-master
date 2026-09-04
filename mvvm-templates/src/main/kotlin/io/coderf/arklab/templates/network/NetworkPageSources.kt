package io.coderf.arklab.templates.network

import com.android.tools.idea.wizard.template.ModuleTemplateData
import com.android.tools.idea.wizard.template.RecipeExecutor
import io.coderf.arklab.templates.common.FileHeader
import io.coderf.arklab.templates.common.ModuleContext
import io.coderf.arklab.templates.common.Naming
import io.coderf.arklab.templates.common.registerActivity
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
    val repositoryClass = "${featureName}RepositoryImpl"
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
import io.coderf.arklab.common.base.BaseActivity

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

    saveNetworkViewModel(viewModelFile, viewModelPackage, repositoryPackage, viewModelClass, repositoryClass, ctx, ktHeader)
    saveNetworkRepository(repositoryFile, repositoryPackage, repositoryClass, ctx, ktHeader)
    saveBlankLayout(layoutFile)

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
    val repositoryClass = "${feature}RepositoryImpl"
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
import io.coderf.arklab.common.base.BaseFragment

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

    saveNetworkViewModel(viewModelFile, viewModelPackage, repositoryPackage, viewModelClass, repositoryClass, ctx, ktHeader)
    saveNetworkRepository(repositoryFile, repositoryPackage, repositoryClass, ctx, ktHeader)
    saveBlankLayout(layoutFile)

    open(fragmentFile)
    open(viewModelFile)
    open(repositoryFile)
    open(layoutFile)
}

private fun RecipeExecutor.saveNetworkViewModel(
    viewModelFile: File,
    viewModelPackage: String,
    repositoryPackage: String,
    viewModelClass: String,
    repositoryClass: String,
    ctx: ModuleContext,
    ktHeader: String,
) {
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

$ktHeader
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
}

private fun RecipeExecutor.saveNetworkRepository(
    repositoryFile: File,
    repositoryPackage: String,
    repositoryClass: String,
    ctx: ModuleContext,
    ktHeader: String,
) {
    save(
        """
package $repositoryPackage

import io.coderf.arklab.common.base.BaseView
import io.coderf.arklab.core.network.BaseNetworkRepository
import ${ctx.appPackage}.api.ApiServiceHelper

$ktHeader
class $repositoryClass(
    private val api: ApiServiceHelper
) : BaseNetworkRepository<BaseView>(boundApiService = api)
""".trimIndent() + "\n",
        repositoryFile,
    )
}

private fun RecipeExecutor.saveBlankLayout(layoutFile: File) {
    save(
        """
<?xml version="1.0" encoding="utf-8"?>
<layout xmlns:android="http://schemas.android.com/apk/res/android">

    <data>
    </data>

    <FrameLayout
        android:layout_width="match_parent"
        android:layout_height="match_parent"
        android:background="@color/default_background" />
</layout>
""".trimIndent() + "\n",
        layoutFile,
    )
}
