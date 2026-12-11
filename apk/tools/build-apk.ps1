# 一键出安卓 APK（Windows）
# 依赖：%LOCALAPPDATA%\AndroidTools\ 下的 jdk21 与 sdk
#   用法：npm run apk            （debug 签名，自己装）
#         npm run apk:release    （release，需要先按手册配签名）
param([switch]$Release)
$ErrorActionPreference = 'Stop'

$root = Split-Path -Parent $PSScriptRoot
$tools = "$env:LOCALAPPDATA\AndroidTools"

if (-not (Test-Path "$tools\jdk21\bin\java.exe")) { throw "缺 JDK 21：$tools\jdk21" }
if (-not (Test-Path "$tools\sdk\platforms\android-35")) { throw "缺 Android SDK：$tools\sdk" }

$env:JAVA_HOME = "$tools\jdk21"
$env:ANDROID_HOME = "$tools\sdk"
$env:ANDROID_SDK_ROOT = $env:ANDROID_HOME

Write-Host "== 同步 app/index.html -> public/ ==" -ForegroundColor Cyan
Push-Location $root
node tools/sync-web.js
if ($LASTEXITCODE -ne 0) { Pop-Location; throw "同步网页失败" }

Write-Host "== cap sync android ==" -ForegroundColor Cyan
npx cap sync android
if ($LASTEXITCODE -ne 0) { Pop-Location; throw "cap sync 失败" }
Pop-Location

$task = if ($Release) { 'assembleRelease' } else { 'assembleDebug' }
$variant = if ($Release) { 'release' } else { 'debug' }
$apkName = if ($Release) { 'todos-release.apk' } else { 'todos-debug.apk' }

# 版本号取自 android/app/build.gradle 的 versionName，额外产出一份带版本号的副本
$ver = '0.0'
$gradleFile = "$root\android\app\build.gradle"
if (Test-Path $gradleFile) {
    $m = [regex]::Match((Get-Content $gradleFile -Raw), 'versionName\s+"([^"]+)"')
    if ($m.Success) { $ver = $m.Groups[1].Value }
}
$apkVerName = if ($Release) { "todos-v$ver-release.apk" } else { "todos-v$ver-debug.apk" }

Write-Host "== gradle $task ==" -ForegroundColor Cyan
Push-Location "$root\android"
.\gradlew.bat $task --no-daemon --console=plain
if ($LASTEXITCODE -ne 0) { Pop-Location; throw "gradle 构建失败" }
Pop-Location

$apk = "$root\android\app\build\outputs\apk\$variant\app-$variant.apk"
if (-not (Test-Path $apk)) { throw "没找到产物：$apk" }

New-Item -ItemType Directory -Force -Path "$root\dist" | Out-Null
$dest = "$root\dist\$apkName"
Copy-Item $apk $dest -Force
Copy-Item $apk "$root\dist\$apkVerName" -Force

$info = Get-Item $dest
Write-Host ("`n完成：{0}  {1:N1} MB" -f $dest, ($info.Length / 1MB)) -ForegroundColor Green
Write-Host ("SHA256 {0}" -f (Get-FileHash $dest -Algorithm SHA256).Hash)

# 自检：APK 里必须带网页
Add-Type -AssemblyName System.IO.Compression.FileSystem
$zip = [IO.Compression.ZipFile]::OpenRead($dest)
$entry = $zip.Entries | Where-Object { $_.FullName -eq 'assets/public/index.html' }
if (-not $entry) {
    $zip.Dispose()
    throw "APK 里没有 assets/public/index.html，cap sync 可能没干活"
}
Write-Host ("自检通过：assets/public/index.html  {0:N1} KB" -f ($entry.Length / 1KB)) -ForegroundColor Green
$zip.Dispose()
