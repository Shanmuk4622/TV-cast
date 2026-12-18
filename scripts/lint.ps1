# Run from the repository root. Uses a disposable view of each module for standalone lint.
$env:ANDROID_HOME="$HOME\AppData\Local\Android\Sdk";$env:JAVA_HOME=Split-Path (Split-Path (Get-Command javac).Source);$env:ANDROID_USER_HOME="$PWD\.local\android";$env:JAVA_OPTS="-Xmx768m -Duser.home=$PWD\.local"; $env:ANDROID_SDK_ROOT=$env:ANDROID_HOME
foreach ($app in 'mobile','tv') {
  $proj="$PWD\.local\lint-$app"
  [void][IO.Directory]::CreateDirectory("$proj\src")
  [void][IO.Directory]::CreateDirectory("$proj\res")
  foreach ($src in "common/src/main/java","platform/java","$app/src/main/java"){Copy-Item "$src\com" "$proj\src" -Recurse -Force}
  Copy-Item "platform\res\*" "$proj\res" -Recurse -Force
  if($app -eq 'tv'){Copy-Item "tv\src\main\res\*" "$proj\res" -Recurse -Force}
  $m=[IO.File]::ReadAllText("$PWD\$app\src\main\AndroidManifest.xml").Replace('<manifest ','<manifest package="com.directcast.'+$app+'" ').Replace('    <uses-permission android:name="android.permission.INTERNET"/>','    <uses-sdk android:minSdkVersion="26" android:targetSdkVersion="35"/><uses-permission android:name="android.permission.INTERNET"/>')
  [IO.File]::WriteAllText("$proj\AndroidManifest.xml",$m)
  [IO.File]::WriteAllText("$proj\project.properties",'target=android-35')
  [void][IO.Directory]::CreateDirectory("$proj\bin\classes")
  $source=(Get-ChildItem "$proj\src" -File -Recurse -Filter *.java).FullName
  javac --release 17 -encoding UTF-8 -cp "$env:ANDROID_HOME\platforms\android-35\android.jar" -d "$proj\bin\classes" $source
  & "$env:ANDROID_HOME\cmdline-tools\latest\bin\lint.bat" --quiet --offline --check NewApi,InlinedApi,MissingPermission,WrongConstant,ResourceType,ObsoleteSdkInt,InvalidPackage,ForegroundServicePermission,WrongThread --text "$proj\issues.txt" $proj
  Get-Content "$proj\issues.txt" -TotalCount 80
}
