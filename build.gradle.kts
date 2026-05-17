plugins {
    id("com.android.application") version "8.7.3" apply false
    id("org.jetbrains.kotlin.android") version "2.0.21" apply false
}

allprojects {
    val projectBuildName = if (path == ":") "root" else path.trim(':').replace(':', '-')
    layout.buildDirectory.set(file("${System.getProperty("user.home")}/.gradle/mane-kelsa-build/$projectBuildName"))
}
