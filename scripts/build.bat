@echo off
setlocal
pushd "%~dp0.."
if not exist "%JAVA_HOME%\bin\javac.exe" for %%I in (javac.exe) do set "JAVA_HOME=%%~dp$PATH:I.."
if not exist "%JAVA_HOME%\bin\javac.exe" goto fail
set "PATH=%JAVA_HOME%\bin;%PATH%"
set "ANDROID_USER_HOME=%CD%\.local\android"
set "GRADLE_USER_HOME=%CD%\.local\gradle"
if not exist "%ANDROID_USER_HOME%" mkdir "%ANDROID_USER_HOME%"
if not defined ANDROID_HOME if defined ANDROID_SDK_ROOT set "ANDROID_HOME=%ANDROID_SDK_ROOT%"
if not defined ANDROID_HOME if exist "%USERPROFILE%\AppData\Local\Android\Sdk\platforms\android-35\android.jar" set "ANDROID_HOME=%USERPROFILE%\AppData\Local\Android\Sdk"
if not defined ANDROID_HOME if exist "%LOCALAPPDATA%\Android\Sdk\platforms\android-35\android.jar" set "ANDROID_HOME=%LOCALAPPDATA%\Android\Sdk"
if exist "%ANDROID_HOME%\platforms\android-35\android.jar" if exist "%ANDROID_HOME%\build-tools\35.0.0\apksigner.bat" goto ready
set "ANDROID_HOME=%CD%\.tools\sdk"
set "ANDROID_SDK_ROOT=%ANDROID_HOME%"
if exist "%ANDROID_HOME%\platforms\android-35\android.jar" if exist "%ANDROID_HOME%\build-tools\35.0.0\apksigner.bat" goto ready
java scripts\Setup.java || goto fail
echo Review the Android SDK terms and respond when prompted.
call "%ANDROID_HOME%\cmdline-tools\latest\bin\sdkmanager.bat" --sdk_root="%ANDROID_HOME%" "platforms;android-35" "build-tools;35.0.0" "platform-tools" || goto fail
:ready
set "ANDROID_SDK_ROOT=%ANDROID_HOME%"
if not exist "%ANDROID_HOME%\platforms\android-35\android.jar" goto fail
call scripts\test.bat || goto fail
if /i "%~1"=="gradle" goto gradle
java scripts\Offline.java "%ANDROID_HOME%" || goto fail
goto verify
:gradle
call gradlew.bat :mobile:assembleDebug :tv:assembleDebug || goto fail
:verify
java scripts\Verify.java "%ANDROID_HOME%" || goto fail
echo DirectCast packages verified. See releases\BUILD.md
popd
exit /b 0
:fail
echo Build incomplete. Read SETUP.md and the error above.
popd
exit /b 1
