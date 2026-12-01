param([string]$Gh = 'gh')
$ErrorActionPreference = 'Stop'
if (-not (Get-Command $Gh -ErrorAction SilentlyContinue)) {
    throw 'Install GitHub CLI from https://cli.github.com/ (or pass -Gh with its full path), then run this script again.'
}
& $Gh auth status --hostname github.com
if ($LASTEXITCODE -ne 0) {
    & $Gh auth login --hostname github.com --git-protocol https --web
    if ($LASTEXITCODE -ne 0) { throw 'GitHub login was not completed.' }
}
$privateDir = Join-Path (Split-Path $PSScriptRoot -Parent) '.signing-private'
$record = Import-Clixml -LiteralPath (Join-Path $privateDir 'credentials.clixml')
function Unprotect-LocalPassword($secure) {
    $ptr = [Runtime.InteropServices.Marshal]::SecureStringToBSTR($secure)
    try { [Runtime.InteropServices.Marshal]::PtrToStringBSTR($ptr) }
    finally { [Runtime.InteropServices.Marshal]::ZeroFreeBSTR($ptr) }
}
$secrets = @{
    ANDROID_KEYSTORE_BASE64 = [Convert]::ToBase64String([IO.File]::ReadAllBytes((Join-Path $privateDir 'notatky-release.jks')))
    ANDROID_KEYSTORE_PASSWORD = Unprotect-LocalPassword $record.StorePassword
    ANDROID_KEY_ALIAS = $record.Alias
    ANDROID_KEY_PASSWORD = Unprotect-LocalPassword $record.KeyPassword
    ANDROID_CERT_SHA256 = (Get-Content -LiteralPath (Join-Path $privateDir 'certificate-sha256.txt') -Raw).Trim()
}
try {
    foreach ($name in $secrets.Keys) {
        # Secret value goes through stdin, not command-line arguments or logs.
        $secrets[$name] | & $Gh secret set $name --repo jetskyi/Notatky
        if ($LASTEXITCODE -ne 0) { throw "Could not save $name. Check repository Actions secrets permissions." }
        Write-Output "Saved $name"
    }
    & $Gh secret list --repo jetskyi/Notatky
    if ($LASTEXITCODE -ne 0) { throw 'Could not verify secret names.' }
} finally { $secrets.Clear() }
