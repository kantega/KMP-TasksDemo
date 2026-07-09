plugins {
    alias(libs.plugins.kotlin.multiplatform)
    alias(libs.plugins.kotlin.serialization)
}

kotlin {
    js {
        outputModuleName = "sharedLogic"
        browser()
        binaries.library()
        useEsModules()
        generateTypeScriptDefinitions()
        compilerOptions {
            target = "es2015"
            optIn.add("kotlin.js.ExperimentalJsExport")
        }
    }


    sourceSets {
        commonMain.dependencies {
            api(projects.core)
            api(libs.ktor.client.core)
            api(libs.ktor.client.resources)
            api(libs.ktor.client.content.negotiation)
            api(libs.ktor.serialization.kotlinx.json)
            api(libs.kotlinx.datetime)
        }
        commonTest.dependencies {
            implementation(libs.kotlin.test)
        }
        jsMain.dependencies {
            implementation(libs.wrappers.browser)
            implementation(libs.ktor.client.js)
            implementation(libs.ktor.serialization.kotlinx.json)
        }
        jsTest.dependencies {
            implementation(libs.kotlin.test)
        }
    }
}