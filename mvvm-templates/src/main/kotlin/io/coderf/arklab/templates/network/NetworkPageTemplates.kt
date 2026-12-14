package io.coderf.arklab.templates.network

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

val networkActivityTemplate
    get() = template {
        name = "Network Activity 空白页（BaseVb + BaseNetworkRepository）"
        description =
            "BaseVbActivity + Hilt ViewModel（构造注入仓库）+ BaseNetworkRepository。" +
                "布局走 ViewBinding；需 DataBinding 时生成后改 BaseActivity 并包 <layout>"
        minApi = 26
        category = Category.Activity
        formFactor = FormFactor.Mobile
        screens = listOf(WizardUiContext.ActivityGallery, WizardUiContext.MenuEntry)
        thumb = { Thumb.NoThumb }

        val activityClass = stringParameter {
            name = "Activity Name"
            default = "BlankActivity"
            help = "Activity 类名，需以 Activity 结尾"
            constraints = listOf(Constraint.CLASS, Constraint.ACTIVITY, Constraint.NONEMPTY)
        }
        val layoutName = stringParameter {
            name = "Layout Name"
            default = "activity_blank"
            help = "ViewBinding 布局文件名（不含 .xml）"
            constraints = listOf(Constraint.LAYOUT, Constraint.UNIQUE, Constraint.NONEMPTY)
            suggest = { activityToLayout(activityClass.value) }
        }
        val activityTitle = stringParameter {
            name = "Title Bar"
            default = "Blank"
            help = "setTitleBar() 返回值"
            constraints = listOf(Constraint.NONEMPTY)
            suggest = {
                activityClass.value.removeSuffix("Activity").ifBlank { "Blank" }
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
            networkActivityRecipe(
                moduleData = data as ModuleTemplateData,
                activityClass = activityClass.value,
                layoutName = layoutName.value,
                activityTitle = activityTitle.value,
                packageName = packageName.value,
                language = language.value,
            )
        }
    }

val networkFragmentTemplate
    get() = template {
        name = "Network Fragment 空白页（BaseVb + BaseNetworkRepository）"
        description =
            "BaseVbFragment + Hilt ViewModel（构造注入仓库）+ BaseNetworkRepository。" +
                "布局走 ViewBinding；需 DataBinding 时生成后改 BaseFragment 并包 <layout>"
        minApi = 26
        category = Category.Fragment
        formFactor = FormFactor.Mobile
        screens = listOf(WizardUiContext.FragmentGallery, WizardUiContext.MenuEntry)
        thumb = { Thumb.NoThumb }

        val fragmentClass = stringParameter {
            name = "Fragment Name"
            default = "BlankFragment"
            help = "Fragment 类名，需以 Fragment 结尾"
            constraints = listOf(Constraint.CLASS, Constraint.NONEMPTY, Constraint.UNIQUE)
        }
        val layoutName = stringParameter {
            name = "Layout Name"
            default = "fragment_blank"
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
            networkFragmentRecipe(
                moduleData = data as ModuleTemplateData,
                fragmentClass = fragmentClass.value,
                layoutName = layoutName.value,
                packageName = packageName.value,
                language = language.value,
            )
        }
    }
