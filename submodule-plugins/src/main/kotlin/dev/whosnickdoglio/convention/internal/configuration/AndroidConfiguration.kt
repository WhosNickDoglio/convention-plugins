// Copyright (C) 2025 Nicholas Doglio
// SPDX-License-Identifier: MIT

package dev.whosnickdoglio.convention.internal.configuration

import com.android.build.api.dsl.ApplicationExtension
import com.android.build.api.dsl.CommonExtension
import com.android.build.api.dsl.KotlinMultiplatformAndroidLibraryTarget
import com.android.build.api.dsl.LibraryExtension
import com.android.build.api.variant.LibraryAndroidComponentsExtension
import java.io.File
import kotlin.jvm.optionals.getOrNull
import org.gradle.api.GradleException
import org.gradle.api.JavaVersion
import org.gradle.api.Project
import org.gradle.api.artifacts.VersionCatalog
import org.gradle.api.plugins.ExtensionAware
import org.jetbrains.kotlin.gradle.dsl.KotlinMultiplatformExtension

internal fun Project.configureAndroid() {
    val android =
        extensions.findByType(LibraryExtension::class.java)
            ?: extensions.findByType(ApplicationExtension::class.java)

    val namespace = this.path.replace("/", "").replace(":", "").replace("-", ".")

    if (android == null) return
    val libs = versionCatalog()

    when (android) {
        is ApplicationExtension -> {
            android.configure(
                namespace = namespace,
                libs = libs,
                baselineFile = file("lint-baseline.xml"),
            )
        }
        is LibraryExtension -> {
            android.configureAndroid(
                androidNameSpace = namespace,
                libs = libs,
                baselineFile = file("lint-baseline.xml"),
            )
            with(extensions.getByType(LibraryAndroidComponentsExtension::class.java)) {
                beforeVariants(selector().all()) { variant ->
                    if (variant.name == "debug") {
                        variant.enable = false
                    } else {
                        val enableAndroidTests =
                            project.layout.projectDirectory.asFile
                                .resolve("src/androidTest")
                                .exists()
                        variant.androidTest.enable = enableAndroidTests
                        variant.androidTest.debuggable = enableAndroidTests
                    }
                }
            }
        }

        else -> {
            throw GradleException("Unknown Android extension")
        }
    }
}

internal fun Project.configureAndroidKmpLibrary() {
    val libs = versionCatalog()
    val baselineLintFile = file("lint-baseline.xml")
    val namespace = this.path.replace("/", "").replace(":", "").replace("-", ".")
    project.extensions.getByType(KotlinMultiplatformExtension::class.java).apply {
        (this as ExtensionAware)
            .extensions
            .getByType(KotlinMultiplatformAndroidLibraryTarget::class.java)
            .configureAndroidKmpLibrary(
                libs = libs,
                name = namespace,
                baselineLintFile = baselineLintFile,
            )
    }
}

private fun KotlinMultiplatformAndroidLibraryTarget.configureAndroidKmpLibrary(
    libs: VersionCatalog,
    name: String,
    baselineLintFile: File,
) {

    minSdk = libs.findVersion("min-sdk").get().requiredVersion.toInt()
    namespace = name
    lint.configure(baselineLintFile)
    when (val sdk = libs.getCompileSdk()) {
        is CompileSdk.Legacy -> {
            compileSdk = sdk.version
        }

        is CompileSdk.Modern -> {
            compileSdk {
                this.version =
                    release(sdk.major) {
                        sdk.minor?.let { minor -> minorApiLevel = minor }
                    }
            }
        }
    }
}

private fun ApplicationExtension.configure(
    namespace: String,
    libs: VersionCatalog,
    baselineFile: File,
) {
    defaultConfig {
        targetSdk {
            release(libs.findVersion("target-sdk").get().requiredVersion.toInt())
        }
    }

    buildTypes { debug { matchingFallbacks += "release" } }

    compileOptions {
        isCoreLibraryDesugaringEnabled = true
        sourceCompatibility = JavaVersion.toVersion(libs.getVersionOrError("jdkTarget"))
        targetCompatibility = JavaVersion.toVersion(libs.getVersionOrError("jdkTarget"))
    }

    configureAndroid(namespace, libs, baselineFile)
}

private fun CommonExtension.configureAndroid(
    androidNameSpace: String,
    libs: VersionCatalog,
    baselineFile: File,
) {
    namespace = androidNameSpace
    when (val sdk = libs.getCompileSdk()) {
        is CompileSdk.Legacy -> {
            compileSdk = sdk.version
        }

        is CompileSdk.Modern -> {
            compileSdk {
                this.version =
                    release(sdk.major) {
                        sdk.minor?.let { minor -> minorApiLevel = minor }
                    }
            }
        }
    }

    defaultConfig.minSdk = libs.findVersion("min-sdk").get().requiredVersion.toInt()

    compileOptions.sourceCompatibility = JavaVersion.VERSION_17
    compileOptions.targetCompatibility = JavaVersion.VERSION_17
    lint.configure(baselineLineFile = baselineFile)
}

internal sealed interface CompileSdk {
    data class Legacy(val version: Int) : CompileSdk

    data class Modern(val major: Int, val minor: Int?) : CompileSdk
}

private fun VersionCatalog.getCompileSdk(): CompileSdk {
    val prefix = "compile-sdk"
    val legacy = findVersion(prefix).getOrNull()?.requiredVersion?.toInt()
    return if (legacy != null) {
        CompileSdk.Legacy(legacy)
    } else {
        val major = findVersion("$prefix-major").getOrNull()?.requiredVersion?.toInt()
        val minor = findVersion("$prefix-minor").getOrNull()?.requiredVersion?.toInt()
        if (major != null) {
            CompileSdk.Modern(major, minor)
        } else {
            throw GradleException(
                "Unknown Compile SDK, please set $prefix-major & $prefix-minor in your version catalog."
            )
        }
    }
}
