@echo off
setlocal
pushd "%~dp0.."
call scripts\test.bat || exit /b 1
javac --release 17 -encoding UTF-8 -cp .local\classes -d .local\classes tests\VideoCheck.java || exit /b 1
call :encode 720 1280 || exit /b 1
call :encode 1280 720 || exit /b 1
java -cp .local\classes VideoCheck || exit /b 1
for %%i in (720 1280) do (
  ffmpeg -v error -y -threads 2 -i .local\%%i.h264 -f framemd5 .local\%%i.md5 || exit /b 1
  ffmpeg -v error -y -threads 2 -i .local\%%i-rx.h264 -f framemd5 .local\%%i-rx.md5 || exit /b 1
  fc.exe /b .local\%%i.md5 .local\%%i-rx.md5 || exit /b 1
)
echo Both decoded frame sets match.
popd
exit /b 0
:encode
ffmpeg -v error -y -f lavfi -i testsrc2=size=%1x%2:rate=30 -frames:v 60 -an -c:v libx264 -threads 2 -preset ultrafast -tune zerolatency -b:v 3M -g 30 -x264-params aud=1:scenecut=0 -f h264 .local\%1.h264
exit /b %errorlevel%
