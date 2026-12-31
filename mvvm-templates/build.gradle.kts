plugins {
    id("java")
    id("org.jetbrains.kotlin.jvm") version "2.3.0"
    id("org.jetbrains.intellij.platform") version "2.20.1"
}

group = "io.coderf.arklab.plugins"
version = "2.1.0"

kotlin {
    jvmToolchain(25)
}

java {
    sourceCompatibility = JavaVersion.VERSION_25
    targetCompatibility = JavaVersion.VERSION_25
}

repositories {
    maven("https://maven.aliyun.com/repository/public")
    mavenCentral()
    intellijPlatform {
        defaultRepositories()
    }
}

dependencies {
    intellijPlatform {
        local(rootProject.providers.gradleProperty("androidStudioPath"))
        bundledPlugin("org.jetbrains.android")
        bundledPlugin("com.intellij.java")
    }
}

intellijPlatform {
    pluginConfiguration {
        id = "io.coderf.arklab.plugins.mvvm.templates"
        name = "ArkLab MVVM Templates"
        version = project.version.toString()

        ideaVersion {
            sinceBuild = rootProject.providers.gradleProperty("pluginSinceBuild")
            untilBuild = rootProject.providers.gradleProperty("pluginUntilBuild")
        }

        description = """
            <p><b>ArkLab MVVM 模板 2.1</b> — 在 Android Studio 的「新建 → Activity / Fragment」里生成 ArkLab 页面脚手架。</p>
            <p>对齐 <code>core-base 4.0</code> 的 MVVM + 单一 UiState：页面继承 <code>BaseVbActivity</code> / <code>BaseVbFragment</code>，
            ViewModel 继承 <code>BaseViewModel&lt;S&gt;</code>。默认使用 <code>EmptyUiState</code>；仅当页面需要订阅业务字段时，才勾选生成同名 UiState。</p>
            <p>生成代码仅为 Kotlin。需要 DataBinding 时，生成后自行改基类并给布局包上 <code>&lt;layout&gt;</code>。</p>
            <ul>
              <li>空白 Activity / Fragment（无网络仓库）</li>
              <li>网络请求 Activity / Fragment</li>
              <li>网络分页列表</li>
              <li>本地 Room Activity / Fragment</li>
              <li>本地 Room 分页列表</li>
              <li>表单提交页</li>
            </ul>
        """.trimIndent()
    }

    buildSearchableOptions = false
}
