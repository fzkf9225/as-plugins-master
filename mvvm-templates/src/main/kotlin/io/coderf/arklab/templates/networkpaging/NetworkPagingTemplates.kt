package io.coderf.arklab.templates.networkpaging

import com.android.tools.idea.wizard.template.Category
import com.android.tools.idea.wizard.template.Constraint
import com.android.tools.idea.wizard.template.FormFactor
import com.android.tools.idea.wizard.template.ModuleTemplateData
import com.android.tools.idea.wizard.template.PackageNameWidget
import com.android.tools.idea.wizard.template.TemplateData
import com.android.tools.idea.wizard.template.TextFieldWidget
import com.android.tools.idea.wizard.template.Thumb
import com.android.tools.idea.wizard.template.WizardUiContext
import com.android.tools.idea.wizard.template.impl.defaultPackageNameParameter
import com.android.tools.idea.wizard.template.stringParameter
import com.android.tools.idea.wizard.template.template
import io.coderf.arklab.templates.common.ModuleContext

val networkPagingFragmentTemplate
    get() = template {
        name = "NetworkPaging Fragment（Flow / BaseVbPagingAdapter）"
        description =
            "【仅 Kotlin】BaseSmartPagingFragment + NetworkFlowPagingViewModel + NetworkPagingRepository + BaseVbPagingAdapter。" +
                "列表壳无 Binding；item 走 ViewBinding。item 若要用 @{}，生成后改 BasePagingAdapter 并包 <layout>"
        minApi = 26
        category = Category.Fragment
        formFactor = FormFactor.Mobile
        screens = listOf(WizardUiContext.FragmentGallery, WizardUiContext.MenuEntry)
        thumb = { Thumb.NoThumb }

        val featureName = stringParameter {
            name = "Feature Name"
            default = "Blank"
            help = "不含 Fragment 后缀，如 Order → OrderFragment / OrderViewModel / OrderQuery"
            constraints = listOf(Constraint.CLASS, Constraint.NONEMPTY, Constraint.UNIQUE)
        }
        val packageName = defaultPackageNameParameter
        widgets(
            TextFieldWidget(featureName),
            PackageNameWidget(packageName),
        )

        recipe = { data: TemplateData ->
            generateNetworkPagingStack(
                ctx = ModuleContext(data as ModuleTemplateData, packageName.value),
                names = NetworkPagingNames(featureName.value),
                includeActivity = false,
                activityTitle = featureName.value,
            )
        }
    }

val networkPagingActivityTemplate
    get() = template {
        name = "NetworkPaging Activity+Fragment（Flow / BaseVb）"
        description =
            "【仅 Kotlin】Host BaseVbActivity + NetworkPaging Fragment 全套。" +
                "页面 / item 默认 ViewBinding；需 DataBinding 时生成后手动改基类并包 <layout>"
        minApi = 26
        category = Category.Activity
        formFactor = FormFactor.Mobile
        screens = listOf(WizardUiContext.ActivityGallery, WizardUiContext.MenuEntry)
        thumb = { Thumb.NoThumb }

        val featureName = stringParameter {
            name = "Feature Name"
            default = "Blank"
            help = "不含 Activity 后缀"
            constraints = listOf(Constraint.CLASS, Constraint.NONEMPTY, Constraint.UNIQUE)
        }
        val activityTitle = stringParameter {
            name = "Title Bar"
            default = "Blank"
            constraints = listOf(Constraint.NONEMPTY)
            suggest = { featureName.value }
        }
        val packageName = defaultPackageNameParameter
        widgets(
            TextFieldWidget(featureName),
            TextFieldWidget(activityTitle),
            PackageNameWidget(packageName),
        )

        recipe = { data: TemplateData ->
            generateNetworkPagingStack(
                ctx = ModuleContext(data as ModuleTemplateData, packageName.value),
                names = NetworkPagingNames(featureName.value),
                includeActivity = true,
                activityTitle = activityTitle.value,
            )
        }
    }
