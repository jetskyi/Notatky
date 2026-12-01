param([Parameter(Mandatory)][ValidateSet('ANDROID_KEYSTORE_BASE64','ANDROID_KEYSTORE_PASSWORD','ANDROID_KEY_ALIAS','ANDROID_KEY_PASSWORD','ANDROID_CERT_SHA256')][string]$Name)
$ErrorActionPreference = 'Stop'
$privateDir = Join-Path (Split-Path $PSScriptRoot -Parent) '.signing-private'
$record = Import-Clixml -LiteralPath (Join-Path $privateDir 'credentials.clixml')
function Unprotect-LocalPassword($secure) {
    $ptr = [Runtime.InteropServices.Marshal]::SecureStringToBSTR($secure)
    try { [Runtime.InteropServices.Marshal]::PtrToStringBSTR($ptr) }
    finally { [Runtime.InteropServices.Marshal]::ZeroFreeBSTR($ptr) }
}
$value = switch ($Name) {
    ANDROID_KEYSTORE_BASE64 { [Convert]::ToBase64String([IO.File]::ReadAllBytes((Join-Path $privateDir 'notatky-release.jks'))) }
    ANDROID_KEYSTORE_PASSWORD { Unprotect-LocalPassword $record.StorePassword }
    ANDROID_KEY_ALIAS { $record.Alias }
    ANDROID_KEY_PASSWORD { Unprotect-LocalPassword $record.KeyPassword }
    ANDROID_CERT_SHA256 { (Get-Content -LiteralPath (Join-Path $privateDir 'certificate-sha256.txt') -Raw).Trim() }
}
Set-Clipboard -Value $value
$value = $null
Write-Output "$Name copied to clipboard. Paste only into the matching GitHub Actions secret or your encrypted password vault. Clear clipboard afterwards."
