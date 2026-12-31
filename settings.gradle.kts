pluginManagement {
    repositories {
        maven("https://maven.aliyun.com/repository/gradle-plugin")
        maven("https://maven.aliyun.com/repository/public")
        gradlePluginPortal()
        mavenCentral()
    }
}

rootProject.name = "as-plugins-master"

// Add future Android Studio / IntelliJ plugins as sibling modules, e.g. include(":foo-plugin")
include(":mvvm-templates")
include(":otitan-templates")
