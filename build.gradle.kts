import kotlinx.validation.ExperimentalBCVApi
import org.jetbrains.kotlin.gradle.targets.js.nodejs.NodeJsRootExtension
import org.jetbrains.kotlin.gradle.targets.js.nodejs.NodeJsRootPlugin
import org.jetbrains.kotlin.gradle.targets.js.yarn.YarnPlugin
import org.jetbrains.kotlin.gradle.targets.js.yarn.YarnRootExtension
import org.jetbrains.kotlin.gradle.targets.native.tasks.KotlinNativeTest
import org.jetbrains.kotlin.gradle.targets.wasm.nodejs.WasmNodeJsRootExtension
import org.jetbrains.kotlin.gradle.targets.wasm.nodejs.WasmNodeJsRootPlugin
import org.jetbrains.kotlin.gradle.targets.wasm.yarn.WasmYarnPlugin
import org.jetbrains.kotlin.gradle.targets.wasm.yarn.WasmYarnRootExtension

plugins {
    alias(libs.plugins.android.application) apply false
    alias(libs.plugins.kotlin.multiplatform) apply false
    alias(libs.plugins.android.library) apply false
    alias(libs.plugins.kotlinx.serialization).apply(false)
    alias(libs.plugins.binary.compatibility.validator)
}

apiValidation {
    ignoredProjects.addAll(
        listOf(
            "multiplatform",
            "shared",
            "androidApp",
            "desktopApp",
            "webApp",
            "android",
            "java"
        )
    )

    @OptIn(ExperimentalBCVApi::class)
    klib {
        enabled = true
        strictValidation = true
    }
}

// webpack 5.108.x, bundled with Kotlin 2.4.21, leaves a bare `import.meta` from kotlinx-io in the
// non-module wasm test bundle, which breaks wasmJsBrowserTest. Later webpack versions rewrite it.
plugins.withType<WasmNodeJsRootPlugin> {
    the<WasmNodeJsRootExtension>().versions.webpack.version = "5.112.2"
}

// Kotlin 2.5.0 defaults to Mocha 11, which pulls in vulnerable diff and serialize-javascript.
plugins.withType<NodeJsRootPlugin> {
    the<NodeJsRootExtension>().versions.mocha.version = "12.0.3"
}

// Ktor requests ws 8.20.1 on both web targets.
val patchedWsVersion = "8.23.4"
plugins.withType<YarnPlugin> {
    the<YarnRootExtension>().apply {
        resolution("ws", patchedWsVersion)
        // Keep Karma's legacy glob and minimatch APIs intact.
        resolution("**/mocha/glob", "15.0.19")
        resolution("**/mocha/minimatch", "11.0.30")
        resolution("**/karma-webpack/minimatch", "11.0.30")
    }
}

plugins.withType<WasmYarnPlugin> {
    the<WasmYarnRootExtension>().resolution("ws", patchedWsVersion)
}

allprojects {
    val rootDir = "${rootProject.rootDir.path}/rssparser/src/commonTest/resources"

    tasks.withType<Test>().configureEach {
        environment("TEST_RESOURCES_ROOT", rootDir)
    }

    tasks.withType<KotlinNativeTest>().configureEach {
        environment("TEST_RESOURCES_ROOT", rootDir)
        // https://stackoverflow.com/questions/34618580/xcrun-is-there-a-way-to-set-environment-variable-via-xcrun-simctl-cli/53604237#53604237
        environment("SIMCTL_CHILD_TEST_RESOURCES_ROOT", rootDir)
    }
}
