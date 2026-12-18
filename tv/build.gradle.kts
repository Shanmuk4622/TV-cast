plugins { id("com.android.application") }
android {
    namespace = "com.directcast.tv"
    compileSdk = 35
    defaultConfig {
        applicationId = "com.directcast.tv"
        minSdk = 26
        targetSdk = 35
        versionCode = 1
        versionName = "1.0"
    }
    sourceSets["main"].java.srcDir("../platform/java")
    sourceSets["main"].res.srcDir("../platform/res")
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
}
dependencies { implementation(project(":common")) }
