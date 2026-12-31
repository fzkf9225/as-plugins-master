package com.casic.otitan.templates.common

import com.android.tools.idea.wizard.template.camelCaseToUnderlines
import java.io.File

object Naming {
    fun featureFromActivity(activityClass: String): String =
        activityClass.removeSuffix("Activity").ifBlank { "Blank" }

    fun featureFromFragment(fragmentClass: String): String =
        fragmentClass.removeSuffix("Fragment").ifBlank { "Blank" }

    fun layoutToBindingClass(layoutName: String): String =
        layoutName
            .split('_')
            .joinToString("") { part -> part.replaceFirstChar { it.titlecaseChar() } } + "Binding"

    fun toSnake(name: String): String = camelCaseToUnderlines(name)

    fun resolvePackageRoot(srcDir: File, basePackage: String): File {
        val packagePath = basePackage.replace('.', File.separatorChar)
        val normalized = srcDir.absolutePath.replace('/', File.separatorChar)

        if (normalized.endsWith(packagePath)) {
            return File(normalized)
        }

        var current: File? = srcDir
        while (current != null) {
            if (current.name == "java" || current.name == "kotlin") {
                return File(current, packagePath)
            }
            current = current.parentFile
        }

        return File(srcDir, packagePath)
    }

    fun basePackage(packageName: String): String = when {
        packageName.endsWith(".activity") -> packageName.removeSuffix(".activity")
        packageName.endsWith(".fragment") -> packageName.removeSuffix(".fragment")
        packageName.endsWith(".viewmodel") -> packageName.removeSuffix(".viewmodel")
        packageName.endsWith(".adapter") -> packageName.removeSuffix(".adapter")
        packageName.endsWith(".repository") -> packageName.removeSuffix(".repository")
        packageName.endsWith(".bean") -> packageName.removeSuffix(".bean")
        packageName.endsWith(".database") -> packageName.removeSuffix(".database")
        else -> packageName
    }

    fun appPackage(
        namespace: String,
        applicationPackage: String?,
        basePackage: String,
    ): String = namespace.ifBlank { applicationPackage.orEmpty() }.ifBlank { basePackage }
}
