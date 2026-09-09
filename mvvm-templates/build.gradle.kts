plugins {
    id("java")
    id("org.jetbrains.kotlin.jvm") version "2.3.0"
    id("org.jetbrains.intellij.platform") version "2.18.1"
}

group = "io.coderf.arklab.plugins"
version = "1.5.0"

kotlin {
    jvmToolchain(21)
}

java {
    sourceCompatibility = JavaVersion.VERSION_21
    targetCompatibility = JavaVersion.VERSION_21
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
            <p><b>ArkLab MVVM Templates</b> — Android Studio 原生模板扩展。</p>
            <p>在 <code>New → Activity / Fragment</code> 中提供基于 ArkLab 的常用脚手架。</p>
            <p><b>新版（Kotlin / Flow）</b>：<code>BaseNetworkRepository</code> /
            <code>NetworkPagingRepository</code> / <code>NetworkFlowPagingViewModel</code></p>
            <ul>
              <li>Network Activity / Fragment 空白页</li>
              <li>NetworkPaging 列表页</li>
              <li>表单 Activity（BaseNetworkRepository）</li>
            </ul>
            <p><b>旧版</b>（RepositoryImpl / PagingRepositoryImpl / BaseRepository）仍保留，菜单名带「旧版」标注。</p>
            <p>生成代码含统一类注释，并自动落到模块包路径下。</p>
        """.trimIndent()
    }

    buildSearchableOptions = false
}
