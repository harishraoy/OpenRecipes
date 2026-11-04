# Creates the Google Play upload key for OpenRecipes and the local keystore.properties
# that the release build reads. Run once from the project root:
#   powershell -ExecutionPolicy Bypass -File scripts\create-upload-key.ps1
#
# The password you type never leaves this computer. keystore.properties and the key file
# are gitignored. BACK UP the key file and password: every Play update must be signed with it.

$ErrorActionPreference = 'Stop'
$root = Split-Path -Parent $PSScriptRoot
$keyDir = Join-Path $root 'upload-key'
$keyFile = Join-Path $keyDir 'openrecipes-upload.jks'
$propsFile = Join-Path $root 'keystore.properties'

if (Test-Path $keyFile) {
    Write-Host "An upload key already exists at $keyFile. Nothing to do." -ForegroundColor Yellow
    exit 0
}

$keytool = $null
if ($env:JAVA_HOME -and (Test-Path (Join-Path $env:JAVA_HOME 'bin\keytool.exe'))) {
    $keytool = Join-Path $env:JAVA_HOME 'bin\keytool.exe'
} else {
    $found = Get-ChildItem "$env:USERPROFILE\AndroidDev\jdk" -Recurse -Filter keytool.exe -ErrorAction SilentlyContinue | Select-Object -First 1
    if ($found) { $keytool = $found.FullName }
}
if (-not $keytool) { throw 'keytool.exe not found. Set JAVA_HOME to a JDK 17 install.' }

Write-Host ''
Write-Host 'Choose a password for your OpenRecipes upload key (at least 8 characters).' -ForegroundColor Cyan
Write-Host 'Save it in your password manager. You need it for every future update.' -ForegroundColor Cyan
while ($true) {
    $p1 = Read-Host 'Password' -AsSecureString
    $p2 = Read-Host 'Repeat password' -AsSecureString
    $a = [Runtime.InteropServices.Marshal]::PtrToStringBSTR([Runtime.InteropServices.Marshal]::SecureStringToBSTR($p1))
    $b = [Runtime.InteropServices.Marshal]::PtrToStringBSTR([Runtime.InteropServices.Marshal]::SecureStringToBSTR($p2))
    if ($a -ne $b) { Write-Host 'Passwords do not match. Try again.' -ForegroundColor Red; continue }
    if ($a.Length -lt 8) { Write-Host 'Use at least 8 characters.' -ForegroundColor Red; continue }
    if ($a -match '[\\\r\n]') { Write-Host 'Avoid backslashes in the password.' -ForegroundColor Red; continue }
    break
}

New-Item -ItemType Directory -Force $keyDir | Out-Null
$env:OR_KEY_PASS = $a
try {
    & $keytool -genkeypair -v -keystore $keyFile -storetype PKCS12 -alias upload `
        -keyalg RSA -keysize 4096 -validity 10000 -dname 'CN=OpenRecipes, O=OpenRecipes' `
        -storepass:env OR_KEY_PASS -keypass:env OR_KEY_PASS | Out-Null
    if ($LASTEXITCODE -ne 0) { throw 'keytool failed.' }
} finally {
    Remove-Item Env:OR_KEY_PASS -ErrorAction SilentlyContinue
}

$props = @"
storeFile=upload-key/openrecipes-upload.jks
storePassword=$a
keyAlias=upload
keyPassword=$a
"@
[IO.File]::WriteAllText($propsFile, $props)

Write-Host ''
Write-Host "Done. Upload key: $keyFile" -ForegroundColor Green
Write-Host 'Now back up the upload-key folder (for example to a USB drive or a private cloud folder).' -ForegroundColor Green
