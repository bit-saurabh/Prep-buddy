import java.security.KeyStore
import java.security.MessageDigest
import java.util.Properties

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.ksp)
    alias(libs.plugins.room)
}

val signingFile = rootProject.file("signing.properties")
check(signingFile.isFile) { "Restore signing.properties from your backup. See docs/SETUP.md." }
val signing = Properties().apply { signingFile.inputStream().use { load(it) } }
fun signingValue(name: String) = signing.getProperty(name)?.takeIf { it.isNotBlank() }
    ?: error("Missing signing property $name. See docs/SETUP.md.")

val externalStore = file(signingValue("storeFile")).canonicalFile
check(externalStore.isFile && !externalStore.toPath().startsWith(rootDir.canonicalFile.toPath())) {
    "Restore the original Prep Buddy keystore outside this checkout. See docs/SETUP.md."
}

// Reject an unrelated key before packaging an APK that cannot update the owner's install.
val expectedCertificate = "a4c92e8362da5216c6656f47922408bebdf7fe5f53c128825bd70f3adb746226"
val signerMatches = runCatching {
    val store = KeyStore.getInstance("PKCS12")
    externalStore.inputStream().use { store.load(it, signingValue("storePassword").toCharArray()) }
    val alias = signingValue("keyAlias")
    val certificate = store.getCertificate(alias)
    val digest = MessageDigest.getInstance("SHA-256").digest(certificate.encoded)
    store.isKeyEntry(alias) && digest.joinToString("") { "%02x".format(it) } == expectedCertificate
}.getOrDefault(false)
check(signerMatches) { "Cannot verify the original signing identity. Restore the signing backup." }

val seedAssets = layout.buildDirectory.dir("generated/studyAssets")
val bundleStudyMaterial = tasks.register<Sync>("bundleStudyMaterial") {
    from(rootProject.file("study material")) {
        include(
            "01-dsa.md",
            "02-oop-and-design-patterns.md",
            "03-dbms-and-sql.md",
            "04-operating-systems-and-networks.md",
            "05-system-design.md",
            "06-web-development.md",
            "07-ai-engineering.md",
            "08-aptitude-introduction-and-hr.md",
        )
        into("study")
    }
    into(seedAssets)
}
tasks.named("preBuild") { dependsOn(bundleStudyMaterial) }

android {
    namespace = "com.prepbuddy.app"
    compileSdk {
        version = release(37) { minorApiLevel = 2 }
    }
    buildToolsVersion = "37.0.0"

    defaultConfig {
        applicationId = "com.prepbuddy.app"
        minSdk = 26
        targetSdk = 37
        versionCode = 13
        versionName = "1.0.0"
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    val stable = signingConfigs.create("stable") {
        storeType = "PKCS12"
        storeFile = externalStore
        storePassword = signingValue("storePassword")
        keyAlias = signingValue("keyAlias")
        keyPassword = signingValue("keyPassword")
    }
    buildTypes {
        debug { signingConfig = stable }
        release {
            signingConfig = stable
            // Preserve the code paths exercised in the debug JVM suite for this handoff.
            isMinifyEnabled = false
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    buildFeatures {
        compose = true
        buildConfig = true
    }

    // Run the same AndroidJUnit4 test sources under Robolectric and package them for Android.
    sourceSets.getByName("main").assets.directories.add(seedAssets.get().asFile.path)
    sourceSets.getByName("test").kotlin.directories.add("src/androidTest/java")
    testOptions.unitTests.isIncludeAndroidResources = true
}

room { schemaDirectory("$projectDir/schemas") }

tasks.withType<Test>().configureEach {
    // Read the real sources on the JVM, independently of asset packaging.
    val study = rootProject.layout.projectDirectory.dir("study material")
    inputs.files(study.asFileTree.matching { include("0[1-8]-*.md") })
    systemProperty("prep.study", study.asFile.absolutePath)
    maxHeapSize = "1024m"
    systemProperty("robolectric.dependency.repo.url", "https://repo.maven.apache.org/maven2")
}

dependencies {
    implementation(libs.glance.appwidget)
    implementation(libs.room.runtime)
    implementation(libs.datastore)
    ksp(libs.room.compiler)
    implementation(libs.lifecycle.compose)
    implementation(libs.lifecycle.viewmodel)
    implementation(platform(libs.compose.bom))
    implementation(libs.activity.compose)
    implementation(libs.compose.material3)
    implementation(libs.compose.ui)
    implementation(libs.navigation.compose)

    testImplementation(libs.junit)
    testImplementation(libs.kotlin.test)
    testImplementation(libs.robolectric)
    testImplementation(libs.android.junit)
    testImplementation(libs.espresso)
    testImplementation(libs.compose.test)
    androidTestImplementation(platform(libs.compose.bom))
    androidTestImplementation(libs.android.junit)
    androidTestImplementation(libs.android.runner)
    androidTestImplementation(libs.espresso)
    androidTestImplementation(libs.compose.test)
}
