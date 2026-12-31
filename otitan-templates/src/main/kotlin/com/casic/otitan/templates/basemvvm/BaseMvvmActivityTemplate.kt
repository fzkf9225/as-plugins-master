package com.casic.otitan.templates.basemvvm

import com.android.tools.idea.wizard.template.Category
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

val baseMvvmActivityTemplate
    get() = template {
        name = "架构｜空白 Activity（无网络仓库）"
        description =
            "生成一个只有标题栏和空白 DataBinding 布局的 Activity。页面继承 BaseActivity，ViewModel 继承 BaseViewModel，不请求网络。" +
                "适合先搭页面骨架。需要发网络请求请改用「架构｜网络请求 Activity」。"
        minApi = 26
        category = Category.Activity
        formFactor = FormFactor.Mobile
        screens = listOf(WizardUiContext.ActivityGallery, WizardUiContext.MenuEntry)
        thumb = { Thumb.NoThumb }

        val activityClass = stringParameter {
            name = "Activity 类名"
            default = "BlankActivity"
            help = "新建 Activity 的类名，需以 Activity 结尾"
            constraints = listOf(Constraint.CLASS, Constraint.ACTIVITY, Constraint.NONEMPTY)
        }
        val layoutName = stringParameter {
            name = "布局文件名"
            default = "activity_blank"
            help = "DataBinding 布局名，不含 .xml；模板会自动包 <layout>"
            constraints = listOf(Constraint.LAYOUT, Constraint.UNIQUE, Constraint.NONEMPTY)
            suggest = { activityToLayout(activityClass.value) }
        }
        val activityTitle = stringParameter {
            name = "标题栏文字"
            default = "Blank"
            help = "setTitleBar() 返回的页面标题"
            constraints = listOf(Constraint.NONEMPTY)
            suggest = { activityClass.value.removeSuffix("Activity").ifBlank { "Blank" } }
        }
        val packageName = defaultPackageNameParameter
        widgets(
            TextFieldWidget(activityClass),
            TextFieldWidget(layoutName),
            TextFieldWidget(activityTitle),
            PackageNameWidget(packageName),
        )

        recipe = { data: TemplateData ->
            baseMvvmActivityRecipe(
                moduleData = data as ModuleTemplateData,
                activityClass = activityClass.value,
                layoutName = layoutName.value,
                activityTitle = activityTitle.value,
                packageName = packageName.value,
            )
        }
    }
