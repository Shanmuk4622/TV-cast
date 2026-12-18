@echo off
setlocal
pushd "%~dp0.."
if not exist .local\classes mkdir .local\classes
for %%i in (phone tv other) do (
 if not exist .local\%%i.p12 keytool -genkeypair -alias %%i -keyalg EC -groupname secp256r1 -dname "CN=Test" -validity 365 -keystore .local\%%i.p12 -storetype PKCS12 -storepass testonly -noprompt || exit /b 1
)
javac --release 17 -encoding UTF-8 -d .local\classes common\src\main\java\com\directcast\common\*.java tests\Checks.java || exit /b 1
java -cp .local\classes Checks
set "result=%ERRORLEVEL%"
popd
exit /b %result%
