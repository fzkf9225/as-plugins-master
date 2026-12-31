package io.coderf.arklab.templates.room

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
import com.android.tools.idea.wizard.template.classToResource
import com.android.tools.idea.wizard.template.impl.defaultPackageNameParameter
import com.android.tools.idea.wizard.template.stringParameter
import com.android.tools.idea.wizard.template.template
import io.coderf.arklab.templates.common.generateUiStateParameter

val roomActivityTemplate
    get() = template {
        name = "ArkLab｜本地 Room Activity"
        description =
            "生成可读写本地数据库的 Activity 骨架：页面、ViewModel、RoomDataRepository，以及 Entity / Dao。" +
                "生成后请把 Entity 加入现有 @Database，配置 ksp room-processor，并用 Hilt 提供 Dao。" +
                "要把查询结果画到界面，请勾选「生成同名 UiState」。列表翻页请改用「本地 Room 分页」。"
        minApi = 26
        category = Category.Activity
        formFactor = FormFactor.Mobile
        screens = listOf(WizardUiContext.ActivityGallery, WizardUiContext.MenuEntry)
        thumb = { Thumb.NoThumb }

        val activityClass = stringParameter {
            name = "Activity 类名"
            default = "LocalActivity"
            help = "Activity 类名；去掉 Activity 后的名字会同时用于 Entity / Dao"
            constraints = listOf(Constraint.CLASS, Constraint.ACTIVITY, Constraint.NONEMPTY)
        }
        val layoutName = stringParameter {
            name = "布局文件名"
            default = "activity_local"
            help = "ViewBinding 布局名，不含 .xml"
            constraints = listOf(Constraint.LAYOUT, Constraint.UNIQUE, Constraint.NONEMPTY)
            suggest = { activityToLayout(activityClass.value) }
        }
        val activityTitle = stringParameter {
            name = "标题栏文字"
            default = "Local"
            constraints = listOf(Constraint.NONEMPTY)
            suggest = {
                activityClass.value.removeSuffix("Activity").ifBlank { "Local" }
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
            roomActivityRecipe(
                moduleData = data as ModuleTemplateData,
                activityClass = activityClass.value,
                layoutName = layoutName.value,
                activityTitle = activityTitle.value,
                packageName = packageName.value,
                generateUiState = generateUiState.value,
            )
        }
    }

val roomFragmentTemplate
    get() = template {
        name = "ArkLab｜本地 Room Fragment"
        description =
            "生成可读写本地数据库的 Fragment 骨架：页面、ViewModel、RoomDataRepository，以及 Entity / Dao。" +
                "生成后请把 Entity 加入现有 @Database，配置 ksp room-processor，并用 Hilt 提供 Dao。" +
                "要把查询结果画到界面，请勾选「生成同名 UiState」。"
        minApi = 26
        category = Category.Fragment
        formFactor = FormFactor.Mobile
        screens = listOf(WizardUiContext.FragmentGallery, WizardUiContext.MenuEntry)
        thumb = { Thumb.NoThumb }

        val fragmentClass = stringParameter {
            name = "Fragment 类名"
            default = "LocalFragment"
            help = "Fragment 类名；去掉 Fragment 后的名字会同时用于 Entity / Dao"
            constraints = listOf(Constraint.CLASS, Constraint.NONEMPTY, Constraint.UNIQUE)
        }
        val layoutName = stringParameter {
            name = "布局文件名"
            default = "fragment_local"
            help = "ViewBinding 布局名，不含 .xml"
            constraints = listOf(Constraint.LAYOUT, Constraint.UNIQUE, Constraint.NONEMPTY)
            suggest = { "fragment_${classToResource(fragmentClass.value.removeSuffix("Fragment"))}" }
        }
        val generateUiState = generateUiStateParameter()
        val packageName = defaultPackageNameParameter
        widgets(
            TextFieldWidget(fragmentClass),
            TextFieldWidget(layoutName),
            PackageNameWidget(packageName),
            CheckBoxWidget(generateUiState),
        )

        recipe = { data: TemplateData ->
            roomFragmentRecipe(
                moduleData = data as ModuleTemplateData,
                fragmentClass = fragmentClass.value,
                layoutName = layoutName.value,
                packageName = packageName.value,
                generateUiState = generateUiState.value,
            )
        }
    }
