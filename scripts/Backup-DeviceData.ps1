param([string]$Adb = 'adb', [Parameter(Mandatory)][string]$OutputFile, [ValidatePattern('^[a-zA-Z0-9._:-]+$')][string]$DeviceSerial)
$ErrorActionPreference = 'Stop'
$OutputFile = [IO.Path]::GetFullPath($OutputFile)
if (Test-Path -LiteralPath $OutputFile) { throw 'Refusing to overwrite an existing backup.' }
Write-Output 'First close the note editor and return to the main list on the phone.'
$deviceArgs = if ($DeviceSerial) { @('-s', $DeviceSerial) } else { @() }
& $Adb @deviceArgs shell am force-stop ua.notatky.app
if ($LASTEXITCODE -ne 0) { throw 'Could not stop the app. Check USB authorization and use one connected device.' }
$start = New-Object Diagnostics.ProcessStartInfo
$start.FileName = $Adb
$start.Arguments = (($deviceArgs + @('exec-out','run-as','ua.notatky.app','tar','-cf','-','databases','shared_prefs')) -join ' ')
$start.UseShellExecute = $false
$start.RedirectStandardOutput = $true
$start.RedirectStandardError = $true
$start.CreateNoWindow = $true
$process = [Diagnostics.Process]::Start($start)
$errors = $process.StandardError.ReadToEndAsync()
$file = [IO.File]::Create($OutputFile)
try { $process.StandardOutput.BaseStream.CopyTo($file) } finally { $file.Dispose() }
$process.WaitForExit()
$errorText = $errors.GetAwaiter().GetResult()
if ($process.ExitCode -ne 0) { throw "Backup failed: $errorText. Do NOT uninstall the old app." }
& tar -tf $OutputFile
if ($LASTEXITCODE -ne 0) { throw 'Invalid TAR. Do NOT uninstall the old app.' }
$hash = Get-FileHash -LiteralPath $OutputFile -Algorithm SHA256
$hash.Hash | Set-Content -LiteralPath ($OutputFile + '.sha256') -Encoding ascii
Write-Output 'Snapshot saved (unencrypted). Contains database/media/audio and SharedPreferences. Copy to encrypted backup storage.'
Write-Output 'A valid TAR and checksum alone do not prove successful restore. Test the portable JSON/ZIP on another device before uninstalling.'
