package io.coderf.arklab.templates.common

import com.android.tools.idea.wizard.template.EnumParameter
import com.android.tools.idea.wizard.template.enumParameter

enum class SourceLanguage(val displayName: String) {
    KOTLIN("Kotlin"),
    JAVA("Java"),
}

fun sourceLanguageParameter(): EnumParameter<SourceLanguage> =
    enumParameter(SourceLanguage::class) {
        name = "Language"
        help = "生成文件的语言"
        default = SourceLanguage.KOTLIN
    }
