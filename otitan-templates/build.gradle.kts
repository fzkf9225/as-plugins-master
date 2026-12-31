plugins {
    id("java")
    id("org.jetbrains.kotlin.jvm") version "2.3.0"
    id("org.jetbrains.intellij.platform") version "2.20.1"
}

group = "com.casic.otitan.plugins"
version = "1.0.0"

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
        id = "com.casic.otitan.plugins.mvvm.templates"
        name = "Otitan MVVM Templates"
        version = project.version.toString()

        ideaVersion {
            sinceBuild = rootProject.providers.gradleProperty("pluginSinceBuild")
            untilBuild = rootProject.providers.gradleProperty("pluginUntilBuild")
        }

        description = """
            <p><b>架构 MVVM 模板 1.0</b> — 在 Android Studio 的「新建 → Activity / Fragment」里生成 android-architecture 页面脚手架。</p>
            <p>对齐 <code>core-base 2.2</code>：页面继承 DataBinding 轨 <code>BaseActivity</code> / <code>BaseFragment</code>，
            ViewModel 继承无泛型 <code>BaseViewModel</code>，请求 UI 走 <code>RequestUi</code>。</p>
            <p>生成代码仅为 Kotlin。模块需开启 <code>dataBinding = true</code>。</p>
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
