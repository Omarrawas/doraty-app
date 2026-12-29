allprojects {
    repositories {
        google()
        mavenCentral()
        maven {
            url = uri("https://storage.googleapis.com/download.flutter.io")
        }
    }
    configurations.all {
        resolutionStrategy {
            force("androidx.browser:browser:1.8.0")
            force("androidx.core:core:1.15.0")
            force("androidx.core:core-ktx:1.15.0")
            force("androidx.activity:activity:1.10.0")
            force("androidx.activity:activity-ktx:1.10.0")
            force("androidx.navigationevent:navigationevent-android:1.0.0")
            force("androidx.datastore:datastore:1.2.1")
            force("androidx.datastore:datastore-android:1.2.1")
            force("androidx.datastore:datastore-core:1.2.1")
            force("androidx.datastore:datastore-core-android:1.2.1")
            force("androidx.datastore:datastore-preferences:1.2.1")
            force("androidx.datastore:datastore-preferences-android:1.2.1")
        }
    }
}

val newBuildDir: Directory = rootProject.layout.buildDirectory.dir("../../build").get()
rootProject.layout.buildDirectory.value(newBuildDir)

subprojects {
    val newSubprojectBuildDir: Directory = newBuildDir.dir(project.name)
    project.layout.buildDirectory.value(newSubprojectBuildDir)
}

subprojects {
    fun ensureCompileSdk36(p: Project) {
        val ext = p.extensions.findByName("android") ?: return
        val current = try {
            val v = ext.javaClass.getMethod("getCompileSdkVersion").invoke(ext) as? String
            v?.removePrefix("android-")?.toIntOrNull()
        } catch (_: Exception) {
            null
        } ?: try {
            ext.javaClass.getMethod("getCompileSdk").invoke(ext) as? Int
        } catch (_: Exception) {
            null
        } ?: 0

        if (current < 36) {
            try {
                ext.javaClass.getMethod("setCompileSdk", java.lang.Integer::class.java).invoke(ext, 36)
                p.logger.lifecycle("Bumped ${p.path} compileSdk from $current to 36")
            } catch (_: Exception) {
                try {
                    ext.javaClass.getMethod("compileSdkVersion", Int::class.javaPrimitiveType).invoke(ext, 36)
                    p.logger.lifecycle("Bumped ${p.path} compileSdkVersion from $current to 36")
                } catch (e: Exception) {
                    p.logger.warn("Could not bump compileSdk for ${p.path}: ${e.message}")
                }
            }
        }
    }

    if (project.name != "app") {
        if (project.state.executed) {
            ensureCompileSdk36(project)
        } else {
            project.afterEvaluate { ensureCompileSdk36(this) }
        }
    }
}

subprojects {
    project.evaluationDependsOn(":app")
}

tasks.register<Delete>("clean") {
    delete(rootProject.layout.buildDirectory)
}