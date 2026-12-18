# Windows build guide

**If you only want to cast, install the two APKs using [INSTALLATION.md](INSTALLATION.md). No development install is needed.**

## Rebuild here

The laptop already has Temurin JDK 21, Android SDK platform 35 and Build Tools 35.0.0. No Android Studio download, Python, emulator or Gradle download is required for the verified path. From a terminal at the repository root run

~~~powershell
.\scripts\build.bat
~~~

The script looks for javac on PATH if JAVA_HOME is stale. It checks ANDROID_HOME, ANDROID_SDK_ROOT and the real user profile's AppData directory because LOCALAPPDATA can be redirected. It runs the desktop tests, compiles each module with the shared code, packages resources with AAPT2, converts classes with D8, adds classes.dex, calls zipalign and apksigner, then checks metadata and signatures. New builds replace the files under releases only after verification. Read the final success line and releases/BUILD.md. A failed build may leave older APKs there.

The standalone build uses a private local test key in .local/debug.p12 and a randomly generated password file beside it. Keep both private. Do not upload .local. Without the same key a rebuild cannot update these APKs in place. This signing process is for local testing only.

## Fresh Windows computer

1. Install a free 64-bit JDK 17 or 21 if needed. Check java -version, javac -version and keytool -help in the terminal.
2. Reuse an existing SDK by setting ANDROID_HOME to the SDK directory. The required files include platforms/android-35/android.jar and build-tools/35.0.0. Platform-tools is optional for USB installation.
3. If the SDK is missing, scripts/build.bat attempts a larger first-time download from Google's SDK repository into .tools. It checks the archive against the repository checksum. Review the SDK terms when prompted. This download path has not run successfully in the restricted workspace.
4. For manual setup download [Android command-line tools for Windows](https://developer.android.com/studio#command-tools). Put the extracted bin and lib inside .tools/sdk/cmdline-tools/latest. Run scripts/build.bat again. To install from an already working SDK Manager choose Android SDK Platform 35, Android SDK Build-Tools 35.0.0 and Platform-Tools. No system image is needed.

## Optional Android Studio and Gradle

Open the directory containing settings.gradle.kts. Use JDK 17 or 21, Gradle 8.11.1 and Android Gradle Plugin 8.9.2. With network access, run the following first so that the bootstrap downloads and verifies the official wrapper JAR against its pinned SHA-256.

~~~powershell
.\gradlew.bat --version
.\scripts\build.bat gradle
~~~

The Gradle distribution also has a pinned checksum. The first Gradle build needs GitHub, services.gradle.org, Google Maven and Maven Central. Do not disable TLS validation. The Gradle route uses a separate debug key and may require reinstalling the packages. It was blocked by DNS here. The offline builder needs no Gradle state. If Python is ever required for maintenance use conda activate cv_conda first.
