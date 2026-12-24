plugins {
    id("ltthuc.primitive.kmp.common")
    id("ltthuc.primitive.android.library")
    id("ltthuc.primitive.kmp.compose")
    id("ltthuc.primitive.kmp.android")
    id("ltthuc.primitive.kmp.ios")
    id("ltthuc.primitive.detekt")
}

android {
    namespace = "me.ltthuc.kmp.core.ui"
    // Needed for BuildConfig.DEBUG (drives debug-only UI like the dev/Others settings section).
    buildFeatures.buildConfig = true
}

kotlin {
    sourceSets {
        commonMain.dependencies {
            implementation(project(":core:model"))
            implementation(project(":core:common"))
            implementation(project(":core:repository"))
            implementation(project(":core:datasource"))
            implementation(project(":core:resource"))

            api(libs.bundles.ui.common)
            api(libs.bundles.compose)
            api(libs.bundles.calf)

            api(libs.adaptive)
            api(libs.adaptive.layout)
            api(libs.lexilabs.basic.ads)
        }

        androidMain.dependencies {
            api(libs.bundles.ui.android)
            api(libs.play.service.ads)
        }

        commonTest.dependencies {
            implementation(kotlin("test"))
        }
    }
}
