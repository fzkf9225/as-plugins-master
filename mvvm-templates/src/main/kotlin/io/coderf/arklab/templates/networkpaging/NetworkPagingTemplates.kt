package io.coderf.arklab.templates.networkpaging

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
import com.android.tools.idea.wizard.template.impl.defaultPackageNameParameter
import com.android.tools.idea.wizard.template.stringParameter
import com.android.tools.idea.wizard.template.template
import io.coderf.arklab.templates.common.ModuleContext
import io.coderf.arklab.templates.common.generateUiStateParameter

val networkPagingFragmentTemplate
    get() = template {
        name = "ArkLab｜网络分页列表 Fragment"
        description =
            "生成可下拉刷新、上拉加载更多的网络列表 Fragment。列表数据走 dataFlow，默认使用 EmptyUiState。" +
                "如果还要记录选中行、筛选条件等非列表字段，请勾选「生成同名 UiState」，页面会重写 render()。" +
                "会同时生成 Adapter、条目布局、查询参数、仓库和 ViewModel。"
        minApi = 26
        category = Category.Fragment
        formFactor = FormFactor.Mobile
        screens = listOf(WizardUiContext.FragmentGallery, WizardUiContext.MenuEntry)
        thumb = { Thumb.NoThumb }

        val featureName = stringParameter {
            name = "功能名"
            default = "Blank"
            help = "不含 Fragment 后缀。例如填 Order，会生成 OrderFragment / OrderViewModel / OrderQuery"
            constraints = listOf(Constraint.CLASS, Constraint.NONEMPTY, Constraint.UNIQUE)
        }
        val generateUiState = generateUiStateParameter()
        val packageName = defaultPackageNameParameter
        widgets(
            TextFieldWidget(featureName),
            PackageNameWidget(packageName),
            CheckBoxWidget(generateUiState),
        )

        recipe = { data: TemplateData ->
            generateNetworkPagingStack(
                ctx = ModuleContext(data as ModuleTemplateData, packageName.value),
                names = NetworkPagingNames(featureName.value),
                includeActivity = false,
                activityTitle = featureName.value,
                generateUiState = generateUiState.value,
            )
        }
    }

val networkPagingActivityTemplate
    get() = template {
        name = "ArkLab｜网络分页列表（含宿主 Activity）"
        description =
            "生成宿主 Activity + 网络分页 Fragment 全套。Activity 只负责标题栏和承载列表，列表状态在 Fragment 的 ViewModel 里。" +
                "需要选中行、筛选等业务字段时，勾选「生成同名 UiState」。"
        minApi = 26
        category = Category.Activity
        formFactor = FormFactor.Mobile
        screens = listOf(WizardUiContext.ActivityGallery, WizardUiContext.MenuEntry)
        thumb = { Thumb.NoThumb }

        val featureName = stringParameter {
            name = "功能名"
            default = "Blank"
            help = "不含 Activity 后缀"
            constraints = listOf(Constraint.CLASS, Constraint.NONEMPTY, Constraint.UNIQUE)
        }
        val activityTitle = stringParameter {
            name = "标题栏文字"
            default = "Blank"
            constraints = listOf(Constraint.NONEMPTY)
            suggest = { featureName.value }
        }
        val generateUiState = generateUiStateParameter()
        val packageName = defaultPackageNameParameter
        widgets(
            TextFieldWidget(featureName),
            TextFieldWidget(activityTitle),
            PackageNameWidget(packageName),
            CheckBoxWidget(generateUiState),
        )

        recipe = { data: TemplateData ->
            generateNetworkPagingStack(
                ctx = ModuleContext(data as ModuleTemplateData, packageName.value),
                names = NetworkPagingNames(featureName.value),
                includeActivity = true,
                activityTitle = activityTitle.value,
                generateUiState = generateUiState.value,
            )
        }
    }
