// Copyright (C) 2025 Nicholas Doglio
// SPDX-License-Identifier: MIT

package dev.whosnickdoglio.convention

import dev.whosnickdoglio.convention.internal.CACHE_FIX_PLUGIN_ID
import dev.whosnickdoglio.convention.internal.configuration.configureAndroidKmpLibrary
import javax.inject.Inject
import org.gradle.api.Action
import org.gradle.api.Project
import org.gradle.api.model.ObjectFactory
import org.jetbrains.kotlin.gradle.dsl.KotlinMultiplatformExtension

public abstract class KmpConventionExtension
@Inject
constructor(objects: ObjectFactory, project: Project) : CoreConventionExtension(objects, project) {

    private val targets = objects.newInstance(TargetHandlerExtension::class.java)

    public fun targets(action: Action<TargetHandlerExtension>) {
        action.execute(targets)
    }
}

public abstract class TargetHandlerExtension
@Inject
constructor(
    private val objects: ObjectFactory,
    private val project: Project,
) {
    public fun android() {
        project.pluginManager.apply("com.android.kotlin.multiplatform.library")
        project.pluginManager.apply(CACHE_FIX_PLUGIN_ID)
        project.configureAndroidKmpLibrary()
    }

    public fun jvm() {
        project.extensions.getByType(KotlinMultiplatformExtension::class.java).apply {
            this.jvm()
        }
    }
}
