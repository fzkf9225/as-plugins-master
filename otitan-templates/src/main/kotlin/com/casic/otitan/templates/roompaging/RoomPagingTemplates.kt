package com.casic.otitan.templates.roompaging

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
import com.casic.otitan.templates.common.ModuleContext

val roomPagingFragmentTemplate
    get() = template {
        name = "架构｜本地 Room 分页列表 Fragment"
        description =
            "生成本地数据库分页列表：可下拉刷新、上拉加载更多，起始页默认从 0 开始。列表数据走 dataFlow。" +
                "生成后请把 Entity 加入现有 @Database，配置 ksp room-processor，并用 Hilt 提供 Dao。"
        minApi = 26
        category = Category.Fragment
        formFactor = FormFactor.Mobile
        screens = listOf(WizardUiContext.FragmentGallery, WizardUiContext.MenuEntry)
        thumb = { Thumb.NoThumb }

        val featureName = stringParameter {
            name = "功能名"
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
        name = "架构｜本地 Room 分页列表（含宿主 Activity）"
        description =
            "生成宿主 Activity + 本地 Room 分页 Fragment 全套。Activity 只负责标题栏和承载列表，分页状态在 Fragment 的 ViewModel 里。" +
                "生成后请把 Entity 加入现有 @Database，配置 ksp room-processor，并用 Hilt 提供 Dao。"
        minApi = 26
        category = Category.Activity
        formFactor = FormFactor.Mobile
        screens = listOf(WizardUiContext.ActivityGallery, WizardUiContext.MenuEntry)
        thumb = { Thumb.NoThumb }

        val featureName = stringParameter {
            name = "功能名"
            default = "Local"
            help = "不含 Activity 后缀"
            constraints = listOf(Constraint.CLASS, Constraint.NONEMPTY, Constraint.UNIQUE)
        }
        val activityTitle = stringParameter {
            name = "标题栏文字"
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
