param([string]$KeytoolPath = 'keytool')
$ErrorActionPreference = 'Stop'
$privateDir = Join-Path (Split-Path $PSScriptRoot -Parent) '.signing-private'
$keyFile = Join-Path $privateDir 'notatky-release.jks'
$credentialsFile = Join-Path $privateDir 'credentials.clixml'
if ((Test-Path -LiteralPath $keyFile) -or (Test-Path -LiteralPath $credentialsFile)) {
    throw 'Signing files already exist. Never replace the permanent key. Use Copy-SigningSecret.ps1.'
}
New-Item -ItemType Directory -Force -Path $privateDir | Out-Null
# Each password has 256 bits of random entropy. No password is printed or placed on a command line.
$random = [System.Security.Cryptography.RandomNumberGenerator]::Create()
function New-SigningPassword {
    $bytes = New-Object byte[] 32
    $random.GetBytes($bytes)
    return [Convert]::ToBase64String($bytes)
}
$storePassword = New-SigningPassword
$keyPassword = New-SigningPassword
$record = [pscustomobject]@{
    Alias = 'notatky'
    StorePassword = ConvertTo-SecureString $storePassword -AsPlainText -Force
    KeyPassword = ConvertTo-SecureString $keyPassword -AsPlainText -Force
}
# Windows DPAPI: encrypted to this Windows user on this computer; not a portable backup.
$record | Export-Clixml -LiteralPath $credentialsFile
$env:NOTATKY_INIT_STORE = $storePassword
$env:NOTATKY_INIT_KEY = $keyPassword
try {
    & $KeytoolPath -genkeypair -noprompt -storetype JKS -keystore $keyFile `
        -alias $record.Alias -keyalg RSA -keysize 3072 -validity 36500 `
        -dname 'CN=Notatky, OU=Application Signing, O=Notatky' `
        -storepass:env NOTATKY_INIT_STORE -keypass:env NOTATKY_INIT_KEY
    if ($LASTEXITCODE -ne 0) { throw 'keytool failed. Preserve the private folder and inspect before retrying.' }
    & $KeytoolPath -exportcert -keystore $keyFile -alias $record.Alias `
        -storepass:env NOTATKY_INIT_STORE -file (Join-Path $privateDir 'certificate.der')
    if ($LASTEXITCODE -ne 0) { throw 'Certificate export failed.' }
    $fingerprint = (Get-FileHash -LiteralPath (Join-Path $privateDir 'certificate.der') -Algorithm SHA256).Hash.ToLowerInvariant()
    $fingerprint | Set-Content -LiteralPath (Join-Path $privateDir 'certificate-sha256.txt') -Encoding ascii
    Write-Output "Permanent key created: $keyFile"
    Write-Output "Public certificate SHA-256: $fingerprint"
    Write-Output 'Make a portable backup of the JKS and BOTH passwords before using it.'
} finally {
    Remove-Item Env:NOTATKY_INIT_STORE,Env:NOTATKY_INIT_KEY -ErrorAction SilentlyContinue
    $storePassword = $null; $keyPassword = $null; $random.Dispose()
}
