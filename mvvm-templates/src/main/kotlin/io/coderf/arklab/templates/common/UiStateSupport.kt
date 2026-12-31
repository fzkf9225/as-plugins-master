package io.coderf.arklab.templates.common

import com.android.tools.idea.wizard.template.BooleanParameter
import com.android.tools.idea.wizard.template.RecipeExecutor
import com.android.tools.idea.wizard.template.booleanParameter
import java.io.File

fun generateUiStateParameter(): BooleanParameter =
    booleanParameter {
        name = "生成同名 UiState"
        help =
            "勾选后会额外生成 state 包下的本页 UiState，ViewModel 改为 BaseViewModel<本页UiState>，" +
                "页面重写 render() 订阅业务字段。不勾选则使用框架 EmptyUiState，适合空壳页和纯列表页。"
        default = false
    }

data class ScreenStateSpec(
    val generateUiState: Boolean,
    val feature: String,
    val statePackage: String,
) {
    val uiStateClass: String = "${feature}UiState"

    val viewModelType: String =
        if (generateUiState) uiStateClass else "EmptyUiState"

    val viewModelImport: String =
        if (generateUiState) {
            "import $statePackage.$uiStateClass"
        } else {
            "import io.coderf.arklab.core.ui.state.EmptyUiState"
        }

    val initialStateExpr: String =
        if (generateUiState) "${uiStateClass}()" else "EmptyUiState.INITIAL"
}

fun RecipeExecutor.saveScreenUiState(
    stateFile: File,
    spec: ScreenStateSpec,
    header: String,
) {
    if (!spec.generateUiState) return
    save(
        """
package ${spec.statePackage}

import io.coderf.arklab.core.ui.state.ScreenChrome
import io.coderf.arklab.core.ui.state.ScreenUiState

$header
/**
 * ${spec.feature} 页屏幕状态。
 *
 * 只放本页需要 render 的业务字段。Loading / Toast / 错误 / 登录跳转写在 [chrome]，由宿主自动渲染。
 * 分页列表数据不要放进这里，继续走 ViewModel 的 dataFlow。
 */
data class ${spec.uiStateClass}(
    override val chrome: ScreenChrome = ScreenChrome(),
    // 在此添加本页业务字段，例如：
    // val title: String = "",
) : ScreenUiState {
    override fun withChrome(chrome: ScreenChrome): ${spec.uiStateClass} = copy(chrome = chrome)
}
""".trimIndent() + "\n",
        stateFile,
    )
}

fun renderOverrideKt(spec: ScreenStateSpec): String {
    if (!spec.generateUiState) return ""
    return """

    override fun render(state: ScreenUiState) {
        val ui = state as? ${spec.uiStateClass} ?: return
        // 示例：binding.tvTitle.text = ui.title
    }
""".trimIndent()
}

fun renderImportsKt(spec: ScreenStateSpec, statePackage: String): String {
    if (!spec.generateUiState) return ""
    return """
import io.coderf.arklab.core.ui.state.ScreenUiState
import $statePackage.${spec.uiStateClass}
""".trimIndent()
}
