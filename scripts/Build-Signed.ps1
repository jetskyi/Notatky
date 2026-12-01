param([Parameter(Mandatory)][ValidateRange(1,2100000000)][int]$VersionCode, [string]$Gradle = 'gradle', [switch]$MigrationApk)
$ErrorActionPreference = 'Stop'
$projectDir = Split-Path $PSScriptRoot -Parent
if ($Gradle -eq 'gradle' -and (Test-Path -LiteralPath (Join-Path $projectDir 'gradlew.bat'))) { $Gradle = Join-Path $projectDir 'gradlew.bat' }
$privateDir = Join-Path $projectDir '.signing-private'
$record = Import-Clixml -LiteralPath (Join-Path $privateDir 'credentials.clixml')
function Unprotect-LocalPassword($secure) {
    $ptr = [Runtime.InteropServices.Marshal]::SecureStringToBSTR($secure)
    try { [Runtime.InteropServices.Marshal]::PtrToStringBSTR($ptr) }
    finally { [Runtime.InteropServices.Marshal]::ZeroFreeBSTR($ptr) }
}
$names = @('NOTATKY_KEYSTORE','NOTATKY_STORE_PASSWORD','NOTATKY_KEY_ALIAS','NOTATKY_KEY_PASSWORD')
$previous = @{}
foreach ($name in $names) { $previous[$name] = [Environment]::GetEnvironmentVariable($name, 'Process') }
try {
    $env:NOTATKY_KEYSTORE = Join-Path $privateDir 'notatky-release.jks'
    $env:NOTATKY_STORE_PASSWORD = Unprotect-LocalPassword $record.StorePassword
    $env:NOTATKY_KEY_ALIAS = $record.Alias
    $env:NOTATKY_KEY_PASSWORD = Unprotect-LocalPassword $record.KeyPassword
    Push-Location $projectDir
    try {
        if ($MigrationApk) {
            & $Gradle --no-daemon :app:assembleDebug "-PnotatkyVersionCode=$VersionCode" '-PnotatkyMigrationSigning=true'
        } else {
            & $Gradle --no-daemon :app:assembleRelease "-PnotatkyVersionCode=$VersionCode"
        }
        if ($LASTEXITCODE -ne 0) { throw 'Signed release build failed.' }
    } finally { Pop-Location }
} finally {
    foreach ($name in $names) { [Environment]::SetEnvironmentVariable($name, $previous[$name], 'Process') }
}
