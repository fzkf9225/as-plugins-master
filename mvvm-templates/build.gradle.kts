plugins {
    id("java")
    id("org.jetbrains.kotlin.jvm") version "2.3.0"
    id("org.jetbrains.intellij.platform") version "2.18.1"
}

group = "io.coderf.arklab.plugins"
version = "2.0.0"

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
            <p><b>ArkLab MVVM Templates 2.0</b> — Android Studio 原生模板扩展。</p>
            <p>对齐 <code>core-base ≥2.2</code> ViewBinding 双轨与 <code>BaseViewModel</code> 2.x（无 Repository 泛型 / 无 createRepository）。</p>
            <p><b>默认 ViewBinding</b>：空壳 Activity / Fragment 继承 <code>BaseVb*</code>，布局无 <code>&lt;layout&gt;</code>。
            需要 DataBinding（<code>@{}</code> / <code>&lt;variable&gt;</code>）时，生成后改为 <code>BaseActivity</code> /
            <code>BaseFragment</code> 并手动包 <code>&lt;layout&gt;</code>。</p>
            <ul>
              <li>BaseVbActivity / BaseVbFragment 空白页</li>
              <li>Network Activity / Fragment（BaseNetworkRepository + 构造注入）</li>
              <li>NetworkPaging 列表（NetworkFlowPagingViewModel + BaseVbPagingAdapter）</li>
              <li>Room Activity / Fragment（RoomDataRepository + Entity/Dao 骨架）</li>
              <li>RoomPaging 列表（RoomFlowPagingViewModel + RoomPagingRepository）</li>
              <li>表单 Activity（ScrollView + CornerButton）</li>
            </ul>
        """.trimIndent()
    }

    buildSearchableOptions = false
}
