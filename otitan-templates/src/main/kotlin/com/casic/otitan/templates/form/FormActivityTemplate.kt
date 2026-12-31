package com.casic.otitan.templates.form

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
import com.android.tools.idea.wizard.template.activityToLayout
import com.android.tools.idea.wizard.template.impl.defaultPackageNameParameter
import com.android.tools.idea.wizard.template.stringParameter
import com.android.tools.idea.wizard.template.template
import com.casic.otitan.templates.common.FileHeader
import com.casic.otitan.templates.common.Layouts
import com.casic.otitan.templates.common.ModuleContext
import com.casic.otitan.templates.common.Naming
import com.casic.otitan.templates.common.registerActivity
import java.io.File

val formActivityTemplate
    get() = template {
        name = "架构｜表单提交页"
        description =
            "生成带滚动区域和底部「提交」按钮的表单 Activity，并附带网络仓库。布局走 DataBinding，适合填写资料后点提交。"
        minApi = 26
        category = Category.Activity
        formFactor = FormFactor.Mobile
        screens = listOf(WizardUiContext.ActivityGallery, WizardUiContext.MenuEntry)
        thumb = { Thumb.NoThumb }

        val activityClass = stringParameter {
            name = "Activity 类名"
            default = "FormActivity"
            help = "新建表单页的类名，需以 Activity 结尾"
            constraints = listOf(Constraint.CLASS, Constraint.ACTIVITY, Constraint.NONEMPTY)
        }
        val layoutName = stringParameter {
            name = "布局文件名"
            default = "activity_form"
            help = "DataBinding 布局名，不含 .xml"
            constraints = listOf(Constraint.LAYOUT, Constraint.UNIQUE, Constraint.NONEMPTY)
            suggest = { activityToLayout(activityClass.value) }
        }
        val activityTitle = stringParameter {
            name = "标题栏文字"
            default = "表单"
            constraints = listOf(Constraint.NONEMPTY)
            suggest = { Naming.featureFromActivity(activityClass.value) }
        }
        val packageName = defaultPackageNameParameter
        widgets(
            TextFieldWidget(activityClass),
            TextFieldWidget(layoutName),
            TextFieldWidget(activityTitle),
            PackageNameWidget(packageName),
        )

        recipe = { data: TemplateData ->
            formActivityRecipe(
                moduleData = data as ModuleTemplateData,
                activityClass = activityClass.value,
                layoutName = layoutName.value,
                activityTitle = activityTitle.value,
                packageName = packageName.value,
            )
        }
    }

fun RecipeExecutor.formActivityRecipe(
    moduleData: ModuleTemplateData,
    activityClass: String,
    layoutName: String,
    activityTitle: String,
    packageName: String,
) {
    val ctx = ModuleContext(moduleData, packageName)
    val feature = Naming.featureFromActivity(activityClass)
    val viewModelClass = "${feature}ViewModel"
    val repositoryClass = "${feature}Repository"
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
import com.casic.otitan.common.base.BaseViewModel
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

import com.casic.otitan.core.network.BaseNetworkRepository
import ${ctx.appPackage}.api.ApiServiceHelper
import javax.inject.Inject

$ktHeader
class $repositoryClass @Inject constructor(
    private val api: ApiServiceHelper,
) : BaseNetworkRepository(boundApiService = api)
""".trimIndent() + "\n",
        repositoryFile,
    )

    save(Layouts.formScaffold(activityClass), layoutFile)

    registerActivity(ctx.manifestOut, "$activityPackage.$activityClass")
    open(activityFile)
    open(viewModelFile)
    open(repositoryFile)
    open(layoutFile)
}
