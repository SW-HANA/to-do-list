# 在 apk 目录执行 npm run apk。-Release 需要另行配置签名。
param([switch]$Release)
$ErrorActionPreference = 'Stop'

$root = Split-Path -Parent $PSScriptRoot
$tools = "$env:LOCALAPPDATA\AndroidTools"
if (Test-Path "$tools\jdk21\bin\java.exe") { $env:JAVA_HOME = "$tools\jdk21" }
if (Test-Path "$tools\sdk\platforms\android-35") {
    $env:ANDROID_HOME = "$tools\sdk"
} elseif (-not $env:ANDROID_HOME) {
    $env:ANDROID_HOME = $env:ANDROID_SDK_ROOT
}
if (-not (Test-Path "$env:JAVA_HOME\bin\java.exe")) { throw '请安装 JDK 21 并设置 JAVA_HOME' }
if (-not (Test-Path "$env:ANDROID_HOME\platforms\android-35")) { throw '请安装 Android SDK 35 并设置 ANDROID_HOME' }
$env:ANDROID_SDK_ROOT = $env:ANDROID_HOME

function Get-StreamSha256([System.IO.Stream]$Stream) {
    $algorithm = [Security.Cryptography.SHA256]::Create()
    try {
        return [BitConverter]::ToString($algorithm.ComputeHash($Stream)).Replace('-', '')
    } finally {
        $algorithm.Dispose()
        $Stream.Dispose()
    }
}

$variant = if ($Release) { 'release' } else { 'debug' }
$task = if ($Release) { 'assembleRelease' } else { 'assembleDebug' }
$gradle = Get-Content "$root\android\app\build.gradle" -Raw
if ($gradle -notmatch '(?m)^\s*versionName\s+"(\d+\.\d+\.\d+)"') { throw '无法读取 Android 版本号' }
$version = $Matches[1]
$package = Get-Content "$root\package.json" -Raw -Encoding UTF8 | ConvertFrom-Json
if ($version -ne $package.version) { throw 'Android 与 package.json 版本不一致' }

Push-Location $root
try {
    node tools/sync-web.js
    if ($LASTEXITCODE -ne 0) { throw '同步网页失败' }
    & '.\node_modules\.bin\cap.cmd' sync android
    if ($LASTEXITCODE -ne 0) { throw 'Capacitor 同步失败' }
    Set-Location android
    .\gradlew.bat $task --no-daemon --console=plain
    if ($LASTEXITCODE -ne 0) { throw "Gradle $task 构建失败" }
} finally {
    Pop-Location
}

$apk = "$root\android\app\build\outputs\apk\$variant\app-$variant.apk"
if (-not (Test-Path $apk)) { throw "找不到 $apk，请检查构建输出和签名配置" }

# 仅在 APK 中的网页与源码完全一致时更新 dist。
Add-Type -AssemblyName System.IO.Compression.FileSystem
$zip = [IO.Compression.ZipFile]::OpenRead($apk)
try {
    $entry = $zip.GetEntry('assets/public/index.html')
    if (-not $entry) { throw 'APK 缺少 assets/public/index.html' }
    $sourceHash = Get-StreamSha256 ([IO.File]::OpenRead("$root\..\app\index.html"))
    if ((Get-StreamSha256 $entry.Open()) -ne $sourceHash) { throw 'APK 网页与源码不一致' }
} finally {
    $zip.Dispose()
}

New-Item -ItemType Directory -Force -Path "$root\dist" | Out-Null
$destination = "$root\dist\todos-v$version-$variant.apk"
Copy-Item $apk "$root\dist\todos-$variant.apk" -Force
Copy-Item $apk $destination -Force
Write-Host ("已生成 {0} ({1:N0} 字节)" -f $destination, (Get-Item $destination).Length)
Write-Host ("SHA-256 " + (Get-StreamSha256 ([IO.File]::OpenRead($destination))))
