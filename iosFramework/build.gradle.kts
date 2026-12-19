import org.jetbrains.kotlin.gradle.plugin.mpp.NativeBuildType

plugins {
    alias(libs.plugins.kotlinMultiplatform)
    alias(libs.plugins.composeMultiplatform)
    alias(libs.plugins.composeCompiler)
}

kotlin {
    explicitApi()

    listOf(iosArm64(), iosSimulatorArm64()).forEach { target ->
        target.binaries.framework {
            baseName = "ComposeApp"
            isStatic = true
            binaryOption("bundleId", "com.hansholz.bestenotenapp.composeapp")
            if (buildType == NativeBuildType.RELEASE) {
                binaryOption("smallBinary", "true")
                binaryOption("latin1Strings", "true")
                // binaryOption("preCodegenInlineThreshold", "40")
            }
        }
    }

    sourceSets {
        commonMain.dependencies {
            implementation(projects.composeApp)
        }
    }
}

// TODO: Use compose.ios.renderingBackend instead when upgrading to the final Compose Multiplatform 1.14.0 release.
// The Simulator keeps Ganesh, as Graphite uses framebuffer fetch on Apple GPUs, which the Metal of the Simulator can't compile
configurations.matching { !it.name.startsWith("iosSimulatorArm64") }.configureEach {
    resolutionStrategy.eachDependency {
        if (requested.group == "org.jetbrains.skiko" && requested.name == "skiko-ganesh-gpu-provider") {
            useTarget("${requested.group}:skiko-graphite-gpu-provider:${requested.version}")
        }
    }
}
