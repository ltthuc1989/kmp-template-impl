@file:Suppress("UnusedPrivateProperty")

import com.android.build.api.variant.ResValue
import com.codingfeline.buildkonfig.compiler.FieldSpec
import org.jetbrains.kotlin.konan.properties.Properties

plugins {
    id("ltthuc.primitive.kmp.common")
    id("ltthuc.primitive.android.application")
    id("ltthuc.primitive.kmp.compose")
    id("ltthuc.primitive.kmp.android")
    id("ltthuc.primitive.kmp.ios")
    id("ltthuc.primitive.detekt")
}

val localProperties = Properties().apply {
    project.rootDir.resolve("local.properties").also {
        if (it.exists()) load(it.inputStream())
    }
}

fun localValue(name: String): String? =
    (localProperties.getProperty(name) ?: System.getenv(name))?.takeIf { it.isNotBlank() }

// ID ứng dụng test công khai của Google (https://developers.google.com/admob/android/test-ads).
// ID đơn vị quảng cáo test nằm trong AdMobTestIds (core:model) vì chọn test/thật ở runtime.
val admobTestAppId = "ca-app-pub-3940256099942544~3347511713"

val admobReleaseKeys = listOf(
    "ADMOB_ANDROID_APP_ID",
    "ADMOB_ANDROID_BANNER_AD_UNIT_ID",
    "ADMOB_ANDROID_INTERSTITIAL_AD_UNIT_ID",
    "ADMOB_ANDROID_REWARDED_AD_UNIT_ID",
)

android {
    namespace = "me.ltthuc.kmp"

    signingConfigs {
        getByName("debug") {
            storeFile = file("${project.rootDir}/gradle/keystore/debug.keystore")
        }
        create("release") {
            storeFile = file("${project.rootDir}/gradle/keystore/release.keystore")
            storePassword = localProperties.getProperty("RELEASE_STORE_PASSWORD") ?: System.getenv("RELEASE_STORE_PASSWORD")
            keyPassword = localProperties.getProperty("RELEASE_KEY_PASSWORD") ?: System.getenv("RELEASE_KEY_PASSWORD")
            keyAlias = localProperties.getProperty("RELEASE_KEY_ALIAS") ?: System.getenv("RELEASE_KEY_ALIAS")
        }
        create("billing") {
            storeFile = file("${project.rootDir}/gradle/keystore/release.keystore")
            storePassword = localProperties.getProperty("RELEASE_STORE_PASSWORD") ?: System.getenv("RELEASE_STORE_PASSWORD")
            keyPassword = localProperties.getProperty("RELEASE_KEY_PASSWORD") ?: System.getenv("RELEASE_KEY_PASSWORD")
            keyAlias = localProperties.getProperty("RELEASE_KEY_ALIAS") ?: System.getenv("RELEASE_KEY_ALIAS")
        }
    }

    buildTypes {
        release {
            signingConfig = signingConfigs.getByName("release")
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
            // RevenueCat's Amazon store module ships `-dontoptimize`, which disables R8 optimization
            // for the whole app (Play Console "DEX optimization 0%"). Its safe rules live in proguard-rules.pro.
            optimization {
                keepRules {
                    ignoreFrom("com.revenuecat.purchases:purchases-store-amazon")
                }
            }
        }
        debug {
            signingConfig = signingConfigs.getByName("debug")
            isDebuggable = true
            versionNameSuffix = ".D"
            applicationIdSuffix = ".debug"
        }
        create("billing") {
            signingConfig = signingConfigs.getByName("billing")
            isDebuggable = true
            matchingFallbacks.add("debug")
        }
    }

    androidComponents {
        onVariants {
            val appName = when (it.buildType) {
                "debug" -> "Grabee Debug"
                "billing" -> "Grabee Billing"
                else -> null
            }

            if (appName != null) {
                it.resValues.apply {
                    put(it.makeResValueKey("string", "app_name"), ResValue(appName, null))
                }
            }

            // Chỉ release dùng ID AdMob thật. Debug/billing luôn dùng ID test của Google:
            // tự bấm vào quảng cáo thật trên máy dev là AdMob khoá tài khoản.
            // Thiếu ID thật thì release bị chặn ở checkAdmobReleaseIds bên dưới.
            val isRelease = it.buildType == "release"
            it.manifestPlaceholders.put(
                "ADMOB_ANDROID_APP_ID",
                if (isRelease) localValue("ADMOB_ANDROID_APP_ID") ?: admobTestAppId else admobTestAppId,
            )

            if (isRelease) {
                it.packaging.resources.excludes.add("META-INF/**")
            }
        }
    }
}

tasks.register<Exec>("installAndLaunchDebug") {
    group = "install"
    description = "Install debug APK on the running emulator and launch the app."
    dependsOn("installDebug")
    val adbPath = "${android.sdkDirectory}/platform-tools/adb"
    // -e = target the running emulator only (ignore physical USB devices)
    commandLine(adbPath, "-e", "shell", "am", "start", "-n", "com.beely.phonicskids.debug/me.ltthuc.kmp.MainActivity")
}

// Chặn bản release thiếu ID AdMob thật. Không chặn lúc cấu hình vì sẽ làm hỏng cả debug.
val checkAdmobReleaseIds by tasks.registering {
    group = "verification"
    description = "Fail the release build when real AdMob IDs are missing from local.properties."
    val missing = admobReleaseKeys.filter { localValue(it) == null }
    doLast {
        if (missing.isNotEmpty()) {
            throw GradleException(
                "Bản release thiếu ID AdMob thật: ${missing.joinToString()}. " +
                    "Thêm vào local.properties (hoặc biến môi trường) rồi build lại.",
            )
        }
    }
}
tasks.matching { it.name == "preReleaseBuild" }.configureEach { dependsOn(checkAdmobReleaseIds) }

kotlin {
    sourceSets {
        commonMain.dependencies {
            implementation(project(":core:common"))
            implementation(project(":core:model"))
            implementation(project(":core:datasource"))
            implementation(project(":core:repository"))
            implementation(project(":core:billing"))
            implementation(project(":core:audio"))
            implementation(project(":core:ui"))
            implementation(project(":core:resource"))

            implementation(project(":feature:home"))
            implementation(project(":feature:setting"))
            implementation(project(":feature:billing"))
            implementation(project(":feature:learningpath"))
            implementation(project(":feature:onboarding"))
            implementation(project(":feature:review"))

            // BackHandler for the internet gate, which must swallow back presses.
            implementation(libs.compose.ui.backhandler)
        }

        androidMain.dependencies {
            // Pulled in transitively at 1.0.1, whose native library is not 16 KB compatible:
            // its RELRO segment is 1-byte aligned, so Android 15+ runs the whole app in page
            // size compatible mode and Play will reject the update. 1.1.0 is the fixed build.
            implementation(libs.androidx.graphics.path)
            implementation(libs.androidx.core.splashscreen)
            implementation(libs.play.review)
            implementation(libs.play.update)
            implementation(libs.koin.androidx.startup)
            implementation(libs.androidx.lifecycle.process)
        }
    }
}

buildkonfig {
    packageName = "me.ltthuc.kmp"

    defaultConfigs {
        fun setField(name: String, defaultValue: String = "") {
            val envValue = System.getenv(name)
            val propertyValue = localProperties.getProperty(name)

            buildConfigField(FieldSpec.Type.STRING, name, propertyValue ?: envValue ?: defaultValue)
        }

        setField("VERSION_NAME", libs.versions.versionName.get())
        setField("VERSION_CODE", libs.versions.versionCode.get())

        // Đặt mặc định ở đây, không ở local.properties: PIN này đi vào phần hướng dẫn App
        // access trên Play Console, nên mọi bản build phải ra cùng một số. Để nó trong
        // local.properties thì một bản build từ máy khác sẽ âm thầm rơi về giá trị khác và
        // người duyệt gõ đúng PIN vẫn bị từ chối. Cũng không phải bí mật: BuildKonfig biên
        // dịch nó thành chuỗi thường, ai giải nén APK cũng đọc được.
        setField("DEVELOPER_PIN", "070689")
        setField("PURCHASE_ANDROID_API_KEY")
        setField("PURCHASE_IOS_API_KEY")

        // Để trống = dùng ID test (xem AppModule). Chỉ bản release mới đọc các giá trị này.
        setField("ADMOB_ANDROID_BANNER_AD_UNIT_ID")
        setField("ADMOB_ANDROID_INTERSTITIAL_AD_UNIT_ID")
        setField("ADMOB_ANDROID_REWARDED_AD_UNIT_ID")

        // Root of the downloadable content tree, served straight off Cloud Storage. Paths under
        // it are `<hash>/<logical path>` and never change once published, so any host works —
        // point this at Cloudflare R2 or a Cloud CDN edge and nothing in the app changes.
        //
        // Bucket `abc-phonics-kids-content` (project abc-phonics-kids, asia-southeast1, closest
        // region to the launch markets) is public-read and holds nothing but lesson media. Deploy
        // with scripts/publish_content.py. Override in local.properties to test against a local
        // server: CONTENT_CDN_BASE_URL=http://10.0.2.2:8000/content
        setField(
            "CONTENT_CDN_BASE_URL",
            "https://storage.googleapis.com/abc-phonics-kids-content/content",
        )
    }
}
