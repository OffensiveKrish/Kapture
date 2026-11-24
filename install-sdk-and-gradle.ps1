$androidSdk = Join-Path $PSScriptRoot ".tools\android-sdk"
$env:JAVA_HOME = Join-Path $PSScriptRoot ".tools\jdk-17"
$env:ANDROID_HOME = $androidSdk
$env:ANDROID_SDK_ROOT = $androidSdk

# Write license hashes
$licDir = Join-Path $androidSdk "licenses"
if (!(Test-Path $licDir)) {
    New-Item -ItemType Directory -Path $licDir -Force | Out-Null
}

$androidSdkLicense = @"
24333f8a6371bfab448b495164f00ce28a12dc10
d56f5187479451eabf01fb78af6dfcb131a6481e
84831b9409646a5d80e44ac366036a304001660d
"@
Set-Content -Path (Join-Path $licDir "android-sdk-license") -Value $androidSdkLicense -NoNewline

$previewLicense = "84831b9409646a5d80e44ac366036a304001660d"
Set-Content -Path (Join-Path $licDir "android-sdk-preview-license") -Value $previewLicense -NoNewline

$intelLicense = "d975f751698a77b662f1254ddbeed3901e1ad6f6"
Set-Content -Path (Join-Path $licDir "intel-android-extra-license") -Value $intelLicense -NoNewline

$sdkmanager = Join-Path $androidSdk "cmdline-tools\latest\bin\sdkmanager.bat"

Write-Host "Installing platforms;android-34 and build-tools;34.0.0..."
& $sdkmanager --sdk_root=$androidSdk "platforms;android-34" "build-tools;34.0.0" "platform-tools"

Write-Host "Download Gradle 8.7..."
$toolsDir = Join-Path $PSScriptRoot ".tools"
$gradleZip = Join-Path $toolsDir "gradle-8.7-bin.zip"
if (!(Test-Path $gradleZip)) {
    curl.exe -L -o $gradleZip "https://github.com/gradle/gradle-distributions/releases/download/v8.7.0/gradle-8.7-bin.zip"
}

$gradleDir = Join-Path $toolsDir "gradle-8.7"
if (!(Test-Path $gradleDir)) {
    Write-Host "Extracting Gradle 8.7..."
    Expand-Archive -Path $gradleZip -DestinationPath $toolsDir -Force
}

Write-Host "Setup complete!"
