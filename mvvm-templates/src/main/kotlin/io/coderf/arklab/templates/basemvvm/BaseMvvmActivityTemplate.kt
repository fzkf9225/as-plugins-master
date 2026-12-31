package io.coderf.arklab.templates.basemvvm

import com.android.tools.idea.wizard.template.Category
import com.android.tools.idea.wizard.template.CheckBoxWidget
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
import io.coderf.arklab.templates.common.generateUiStateParameter

val baseMvvmActivityTemplate
    get() = template {
        name = "ArkLab｜空白 Activity（无网络仓库）"
        description =
            "生成一个只有标题栏和空白布局的 Activity。页面走 ViewBinding，ViewModel 默认使用 EmptyUiState，不请求网络。" +
                "如果本页需要把文字、开关等业务字段画到界面上，请勾选「生成同名 UiState」。" +
                "需要发网络请求请改用「网络请求 Activity」；需要 DataBinding 时，生成后自行改基类并给布局包上 <layout>。"
        minApi = 26
        category = Category.Activity
        formFactor = FormFactor.Mobile
        screens = listOf(
            WizardUiContext.ActivityGallery,
            WizardUiContext.MenuEntry,
        )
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
            help = "ViewBinding 布局名，不含 .xml，无需外包 <layout>"
            constraints = listOf(Constraint.LAYOUT, Constraint.UNIQUE, Constraint.NONEMPTY)
            suggest = { activityToLayout(activityClass.value) }
        }

        val activityTitle = stringParameter {
            name = "标题栏文字"
            default = "Blank"
            help = "setTitleBar() 返回的页面标题"
            constraints = listOf(Constraint.NONEMPTY)
            suggest = {
                activityClass.value.removeSuffix("Activity").ifBlank { "Blank" }
            }
        }

        val generateUiState = generateUiStateParameter()
        val packageName = defaultPackageNameParameter

        widgets(
            TextFieldWidget(activityClass),
            TextFieldWidget(layoutName),
            TextFieldWidget(activityTitle),
            PackageNameWidget(packageName),
            CheckBoxWidget(generateUiState),
        )

        recipe = { data: TemplateData ->
            baseMvvmActivityRecipe(
                moduleData = data as ModuleTemplateData,
                activityClass = activityClass.value,
                layoutName = layoutName.value,
                activityTitle = activityTitle.value,
                packageName = packageName.value,
                generateUiState = generateUiState.value,
            )
        }
    }
