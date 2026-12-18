@echo off
setlocal
pushd "%~dp0"
if not exist "%JAVA_HOME%\bin\java.exe" set "JAVA_HOME="
if not defined JAVA_HOME for %%I in (java.exe) do set "JAVA_HOME=%%~dp$PATH:I.."
if not defined GRADLE_USER_HOME set "GRADLE_USER_HOME=%CD%\.local\gradle"
if not defined ANDROID_USER_HOME set "ANDROID_USER_HOME=%CD%\.local\android"
"%JAVA_HOME%\bin\java.exe" scripts\Bootstrap.java
if errorlevel 1 exit /b 1
"%JAVA_HOME%\bin\java.exe" -classpath gradle\wrapper\gradle-wrapper.jar org.gradle.wrapper.GradleWrapperMain %*
set "result=%ERRORLEVEL%"
popd
exit /b %result%
