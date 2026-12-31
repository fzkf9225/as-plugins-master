package io.coderf.arklab.templates

import com.android.tools.idea.wizard.template.Template
import com.android.tools.idea.wizard.template.WizardTemplateProvider
import io.coderf.arklab.templates.basemvvm.baseMvvmActivityTemplate
import io.coderf.arklab.templates.form.formActivityTemplate
import io.coderf.arklab.templates.fragment.baseFragmentTemplate
import io.coderf.arklab.templates.network.networkActivityTemplate
import io.coderf.arklab.templates.network.networkFragmentTemplate
import io.coderf.arklab.templates.networkpaging.networkPagingActivityTemplate
import io.coderf.arklab.templates.networkpaging.networkPagingFragmentTemplate
import io.coderf.arklab.templates.room.roomActivityTemplate
import io.coderf.arklab.templates.room.roomFragmentTemplate
import io.coderf.arklab.templates.roompaging.roomPagingActivityTemplate
import io.coderf.arklab.templates.roompaging.roomPagingFragmentTemplate

/**
 * ArkLab MVVM 模板（对齐 core-base 4.0：ViewBinding 轨 + BaseViewModel&lt;S&gt; + 可选本页 UiState）。
 *
 * 默认生成 ViewBinding 空壳页（`BaseVb*`）；需要 DataBinding 时生成后手动改基类并包 `<layout>`。
 * 生成代码仅为 Kotlin。
 */
class ArkLabTemplateProvider : WizardTemplateProvider() {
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
