package io.coderf.arklab.templates.room

import com.android.tools.idea.wizard.template.Category
import com.android.tools.idea.wizard.template.Constraint
import com.android.tools.idea.wizard.template.EnumWidget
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
import io.coderf.arklab.templates.common.sourceLanguageParameter

val roomActivityTemplate
    get() = template {
        name = "Room Activity 空白页（BaseVb + RoomDataRepository）"
        description =
            "BaseVbActivity + Hilt ViewModel + RoomDataRepository + Entity/Dao 骨架。" +
                "需自行：Entity 加入 @Database、ksp room-processor、Hilt 提供 Dao。" +
                "列表分页请用 RoomPaging 模板"
        minApi = 26
        category = Category.Activity
        formFactor = FormFactor.Mobile
        screens = listOf(WizardUiContext.ActivityGallery, WizardUiContext.MenuEntry)
        thumb = { Thumb.NoThumb }

        val activityClass = stringParameter {
            name = "Activity Name"
            default = "LocalActivity"
            help = "Activity 类名；Feature 取自去掉 Activity 后缀（同时用于 Entity/Dao 名）"
            constraints = listOf(Constraint.CLASS, Constraint.ACTIVITY, Constraint.NONEMPTY)
        }
        val layoutName = stringParameter {
            name = "Layout Name"
            default = "activity_local"
            help = "ViewBinding 布局文件名（不含 .xml）"
            constraints = listOf(Constraint.LAYOUT, Constraint.UNIQUE, Constraint.NONEMPTY)
            suggest = { activityToLayout(activityClass.value) }
        }
        val activityTitle = stringParameter {
            name = "Title Bar"
            default = "Local"
            constraints = listOf(Constraint.NONEMPTY)
            suggest = {
                activityClass.value.removeSuffix("Activity").ifBlank { "Local" }
            }
        }
        val language = sourceLanguageParameter()
        val packageName = defaultPackageNameParameter
        widgets(
            TextFieldWidget(activityClass),
            TextFieldWidget(layoutName),
            TextFieldWidget(activityTitle),
            PackageNameWidget(packageName),
            EnumWidget(language),
        )

        recipe = { data: TemplateData ->
            roomActivityRecipe(
                moduleData = data as ModuleTemplateData,
                activityClass = activityClass.value,
                layoutName = layoutName.value,
                activityTitle = activityTitle.value,
                packageName = packageName.value,
                language = language.value,
            )
        }
    }

val roomFragmentTemplate
    get() = template {
        name = "Room Fragment 空白页（BaseVb + RoomDataRepository）"
        description =
            "BaseVbFragment + Hilt ViewModel + RoomDataRepository + Entity/Dao 骨架。" +
                "需自行：Entity 加入 @Database、ksp room-processor、Hilt 提供 Dao"
        minApi = 26
        category = Category.Fragment
        formFactor = FormFactor.Mobile
        screens = listOf(WizardUiContext.FragmentGallery, WizardUiContext.MenuEntry)
        thumb = { Thumb.NoThumb }

        val fragmentClass = stringParameter {
            name = "Fragment Name"
            default = "LocalFragment"
            help = "Fragment 类名；Feature 取自去掉 Fragment 后缀"
            constraints = listOf(Constraint.CLASS, Constraint.NONEMPTY, Constraint.UNIQUE)
        }
        val layoutName = stringParameter {
            name = "Layout Name"
            default = "fragment_local"
            help = "ViewBinding 布局文件名（不含 .xml）"
            constraints = listOf(Constraint.LAYOUT, Constraint.UNIQUE, Constraint.NONEMPTY)
            suggest = { "fragment_${classToResource(fragmentClass.value.removeSuffix("Fragment"))}" }
        }
        val language = sourceLanguageParameter()
        val packageName = defaultPackageNameParameter
        widgets(
            TextFieldWidget(fragmentClass),
            TextFieldWidget(layoutName),
            PackageNameWidget(packageName),
            EnumWidget(language),
        )

        recipe = { data: TemplateData ->
            roomFragmentRecipe(
                moduleData = data as ModuleTemplateData,
                fragmentClass = fragmentClass.value,
                layoutName = layoutName.value,
                packageName = packageName.value,
                language = language.value,
            )
        }
    }
