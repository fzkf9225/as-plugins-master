package io.coderf.arklab.templates.roompaging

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

val roomPagingFragmentTemplate
    get() = template {
        name = "RoomPaging Fragment（Flow / RoomFlowPagingViewModel）"
        description =
            "【仅 Kotlin】BaseSmartPagingFragment + RoomFlowPagingViewModel + RoomPagingRepository + BaseVbPagingAdapter。" +
                "起始页默认 0。需自行：Entity 加入 @Database、ksp room-processor、Hilt 提供 Dao"
        minApi = 26
        category = Category.Fragment
        formFactor = FormFactor.Mobile
        screens = listOf(WizardUiContext.FragmentGallery, WizardUiContext.MenuEntry)
        thumb = { Thumb.NoThumb }

        val featureName = stringParameter {
            name = "Feature Name"
            default = "Local"
            help = "不含 Fragment 后缀；同时用于 Entity / Dao / Repository 名"
            constraints = listOf(Constraint.CLASS, Constraint.NONEMPTY, Constraint.UNIQUE)
        }
        val packageName = defaultPackageNameParameter
        widgets(
            TextFieldWidget(featureName),
            PackageNameWidget(packageName),
        )

        recipe = { data: TemplateData ->
            generateRoomPagingStack(
                ctx = ModuleContext(data as ModuleTemplateData, packageName.value),
                names = RoomPagingNames(featureName.value),
                includeActivity = false,
                activityTitle = featureName.value,
            )
        }
    }

val roomPagingActivityTemplate
    get() = template {
        name = "RoomPaging Activity+Fragment（Flow / BaseVb）"
        description =
            "【仅 Kotlin】Host BaseVbActivity + RoomPaging Fragment 全套（RoomFlowPagingViewModel）。" +
                "需自行：Entity 加入 @Database、ksp room-processor、Hilt 提供 Dao"
        minApi = 26
        category = Category.Activity
        formFactor = FormFactor.Mobile
        screens = listOf(WizardUiContext.ActivityGallery, WizardUiContext.MenuEntry)
        thumb = { Thumb.NoThumb }

        val featureName = stringParameter {
            name = "Feature Name"
            default = "Local"
            help = "不含 Activity 后缀"
            constraints = listOf(Constraint.CLASS, Constraint.NONEMPTY, Constraint.UNIQUE)
        }
        val activityTitle = stringParameter {
            name = "Title Bar"
            default = "Local"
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
            generateRoomPagingStack(
                ctx = ModuleContext(data as ModuleTemplateData, packageName.value),
                names = RoomPagingNames(featureName.value),
                includeActivity = true,
                activityTitle = activityTitle.value,
            )
        }
    }
