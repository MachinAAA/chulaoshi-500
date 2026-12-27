import org.jetbrains.compose.desktop.application.dsl.TargetFormat

plugins {
    kotlin("jvm") version "2.0.21"
    id("org.jetbrains.kotlin.plugin.compose") version "2.0.21"
    id("org.jetbrains.compose") version "1.7.3"
}

repositories {
    google()
    mavenCentral()
}

dependencies {
    implementation(compose.desktop.currentOs)
    implementation(compose.material3)
    implementation("org.json:json:20240303")
}

kotlin {
    jvmToolchain(21)
}

compose.desktop {
    application {
        mainClass = "com.chjzh.quiz.desktop.MainKt"
        nativeDistributions {
            targetFormats(TargetFormat.Msi, TargetFormat.AppImage)
            packageName = "Chulaoshi500"
            packageVersion = "1.0.0"
            description = "褚老师精选500题 桌面版"
            vendor = "MachinAAA"
            windows {
                menuGroup = "褚老师精选500题"
                shortcut = true
                perUserInstall = true
                upgradeUuid = "5b0f2c1a-8c3d-4b1e-9a55-2c7f3e6d9b10"
                iconFile.set(project.file("icons/app.ico"))
            }
        }
    }
}
