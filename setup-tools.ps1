$ErrorActionPreference = "Stop"

$jdkZipUrl = "https://download.visualstudio.microsoft.com/download/pr/58dca6c6-c3c9-4daa-8e17-b7d0df501afc/667a0e2c93e1aab8df0707a31c42d190/microsoft-jdk-17.0.12-windows-x64.zip"
$cmdlineToolsZipUrl = "https://dl.google.com/android/repository/commandlinetools-win-11076708_latest.zip"

$baseDir = Join-Path $PSScriptRoot ".tools"
if (!(Test-Path $baseDir)) {
    New-Item -ItemType Directory -Path $baseDir -Force | Out-Null
}

$jdkZip = Join-Path $baseDir "jdk17.zip"
$cmdlineZip = Join-Path $baseDir "cmdline-tools.zip"

Write-Host "Downloading OpenJDK 17..."
if (!(Test-Path $jdkZip)) {
    curl.exe -L -o $jdkZip $jdkZipUrl
}

$jdkDir = Join-Path $baseDir "jdk-17"
if (!(Test-Path $jdkDir)) {
    Write-Host "Extracting OpenJDK 17..."
    Expand-Archive -Path $jdkZip -DestinationPath $baseDir -Force
    $extractedJdk = Get-ChildItem -Path $baseDir -Directory | Where-Object { $_.Name -like "*jdk-17*" -and $_.Name -ne "jdk-17" }
    if ($extractedJdk) {
        Rename-Item -Path $extractedJdk.FullName -NewName "jdk-17"
    }
}

Write-Host "Downloading Android Commandline Tools..."
if (!(Test-Path $cmdlineZip)) {
    curl.exe -L -o $cmdlineZip $cmdlineToolsZipUrl
}

$androidHome = Join-Path $baseDir "android-sdk"
$cmdlineToolsTarget = Join-Path $androidHome "cmdline-tools\latest"
if (!(Test-Path $cmdlineToolsTarget)) {
    Write-Host "Extracting Android Commandline Tools..."
    $tempCmdline = Join-Path $baseDir "temp-cmdline"
    Expand-Archive -Path $cmdlineZip -DestinationPath $tempCmdline -Force
    New-Item -ItemType Directory -Path $cmdlineToolsTarget -Force | Out-Null
    Copy-Item -Path (Join-Path $tempCmdline "cmdline-tools\*") -Destination $cmdlineToolsTarget -Recurse -Force
    Remove-Item -Path $tempCmdline -Recurse -Force -ErrorAction SilentlyContinue
}

Write-Host "Android and JDK tools setup complete."
