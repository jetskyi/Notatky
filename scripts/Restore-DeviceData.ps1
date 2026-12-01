param([string]$Adb = 'adb', [Parameter(Mandatory)][string]$InputFile, [ValidatePattern('^[a-zA-Z0-9._:-]+$')][string]$DeviceSerial)
$ErrorActionPreference = 'Stop'
# This script NEVER uninstalls an app. Install the permanent-signed migration APK
# on an EMPTY installation after the owner has independently verified backups.
$InputFile = [IO.Path]::GetFullPath($InputFile)
$expected = (Get-Content -LiteralPath ($InputFile + '.sha256') -Raw).Trim()
if ((Get-FileHash -LiteralPath $InputFile -Algorithm SHA256).Hash -ne $expected) { throw 'Backup checksum mismatch.' }
$entries = @(& tar -tf $InputFile)
if ($LASTEXITCODE -ne 0 -or -not ($entries -contains 'databases/notes.db')) { throw 'Invalid snapshot or missing notes.db.' }
foreach ($entry in $entries) {
    if ($entry -notmatch '^(databases|shared_prefs)/' -or $entry -match '(^|/)\.\.(/|$)' -or $entry.Contains('\')) { throw 'Unexpected snapshot path.' }
}
$confirmation = Read-Host 'This replaces data in the installed migration APK. Type RESTORE only for an empty test/transition installation'
if ($confirmation -cne 'RESTORE') { throw 'Cancelled.' }
$deviceArgs = if ($DeviceSerial) { @('-s', $DeviceSerial) } else { @() }
& $Adb @deviceArgs shell am force-stop ua.notatky.app
if ($LASTEXITCODE -ne 0) { throw 'Could not stop app.' }
# Android tar on some devices cannot seek over this archive when reading a pipe.
# Use a temporary regular file, then remove it even when extraction fails.
$remoteFile = '/data/local/tmp/notatky-restore-' + [Guid]::NewGuid().ToString('N') + '.tar'
try {
    & $Adb @deviceArgs push $InputFile $remoteFile
    if ($LASTEXITCODE -ne 0) { throw 'Could not transfer snapshot.' }
    & $Adb @deviceArgs shell run-as ua.notatky.app tar -xf $remoteFile
    if ($LASTEXITCODE -ne 0) { throw 'Snapshot extraction failed. Preserve the backups; do not delete any source data.' }
} finally {
    & $Adb @deviceArgs shell rm -f $remoteFile
}
Write-Output 'Snapshot extracted. Open the app, check ALL data, then update to the higher-versionCode release APK signed with the same permanent key.'
Write-Output 'Re-enable notification and exact-alarm permissions in Android. Keep both backups and the old APK.'
