package com.casic.otitan.templates

import com.android.tools.idea.wizard.template.Template
import com.android.tools.idea.wizard.template.WizardTemplateProvider
import com.casic.otitan.templates.basemvvm.baseMvvmActivityTemplate
import com.casic.otitan.templates.form.formActivityTemplate
import com.casic.otitan.templates.fragment.baseFragmentTemplate
import com.casic.otitan.templates.network.networkActivityTemplate
import com.casic.otitan.templates.network.networkFragmentTemplate
import com.casic.otitan.templates.networkpaging.networkPagingActivityTemplate
import com.casic.otitan.templates.networkpaging.networkPagingFragmentTemplate
import com.casic.otitan.templates.room.roomActivityTemplate
import com.casic.otitan.templates.room.roomFragmentTemplate
import com.casic.otitan.templates.roompaging.roomPagingActivityTemplate
import com.casic.otitan.templates.roompaging.roomPagingFragmentTemplate

/**
 * android-architecture 模板：DataBinding 轨 BaseActivity / BaseFragment + BaseViewModel(Application)。
 */
class OtitanTemplateProvider : WizardTemplateProvider() {
    override fun getTemplates(): List<Template> = listOf(
        baseMvvmActivityTemplate,
        baseFragmentTemplate,
        networkActivityTemplate,
        networkFragmentTemplate,
        networkPagingFragmentTemplate,
        networkPagingActivityTemplate,
        roomActivityTemplate,
        roomFragmentTemplate,
        roomPagingFragmentTemplate,
        roomPagingActivityTemplate,
        formActivityTemplate,
    )
}
