package io.coderf.arklab.templates.common

import com.android.tools.idea.wizard.template.EnumParameter
import com.android.tools.idea.wizard.template.enumParameter

/**
 * 源码语言。枚举常量名保持 KOTLIN/JAVA（代码分支判断用），
 * [toString] 返回首字母大写展示名，供向导 EnumWidget 显示为 Kotlin / Java。
 */
enum class SourceLanguage(val displayName: String) {
    KOTLIN("Kotlin"),
    JAVA("Java");

    override fun toString(): String = displayName
}

fun sourceLanguageParameter(): EnumParameter<SourceLanguage> =
    enumParameter(SourceLanguage::class) {
        name = "Language"
        help = "生成文件的语言。同一模板内全部源文件使用所选语言，不混用 Kotlin / Java"
        default = SourceLanguage.KOTLIN
    }
