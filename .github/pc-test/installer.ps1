# Uji installer di Windows: foto layar, klik Pasang, buka aplikasi, copot.
param([string]$Setup)
$ErrorActionPreference = 'Stop'
Add-Type -AssemblyName System.Windows.Forms, System.Drawing, UIAutomationClient, UIAutomationTypes
$shots = "$PSScriptRoot/shots"; New-Item -ItemType Directory -Force $shots | Out-Null
function Shot($name) {
  $b = [System.Windows.Forms.Screen]::PrimaryScreen.Bounds
  $i = New-Object System.Drawing.Bitmap $b.Width, $b.Height
  [System.Drawing.Graphics]::FromImage($i).CopyFromScreen(0, 0, 0, 0, $i.Size)
  $i.Save("$shots/$name.png")
}
function Press($window, $id) {
  $cond = New-Object System.Windows.Automation.PropertyCondition ([System.Windows.Automation.AutomationElement]::AutomationIdProperty), $id
  $el = $window.FindFirst([System.Windows.Automation.TreeScope]::Descendants, $cond)
  if (-not $el) { throw "tombol $id tidak ada" }
  $el.GetCurrentPattern([System.Windows.Automation.InvokePattern]::Pattern).Invoke()
}
function Check($ok, $what) { if (-not $ok) { throw "GAGAL: $what" } else { Write-Host "OK: $what" } }

$p = Start-Process $Setup -PassThru
Start-Sleep 8
Shot 'i1-installer'
$p.Refresh()
$win = [System.Windows.Automation.AutomationElement]::FromHandle($p.MainWindowHandle)
Press $win 'pasang'
Start-Sleep 6
Shot 'i2-selesai'
$key = 'HKCU:\Software\Microsoft\Windows\CurrentVersion\Uninstall\AllMonitor'
$dir = (Get-ItemProperty $key).InstallLocation
Write-Host "terpasang di $dir"
Check (-not $dir.StartsWith('C:')) 'dipasang di luar drive C'
Check (Test-Path "$dir\AllMonitor.exe") 'aplikasi ada'
Press $win 'pasang'   # tombol berubah menjadi "Buka All Monitor"
Start-Sleep 10
$app = Get-Process AllMonitor -ErrorAction SilentlyContinue
Check ($null -ne $app) 'aplikasi terbuka'
Shot 'i3-aplikasi'
$app.CloseMainWindow() | Out-Null; Start-Sleep 5
Get-Process AllMonitor -ErrorAction SilentlyContinue | Stop-Process -Force
Start-Sleep 3
Check (Test-Path "$dir\Data\Browser") 'data dibuat di folder aplikasi'
Set-Content "$dir\Data\penanda.txt" 'data pengguna'

# pasang ulang (perbarui) tidak boleh mengubah data
$u = Start-Process $Setup -ArgumentList '/silent', "/dir=$dir" -PassThru -Wait
Check ($u.ExitCode -eq 0) 'perbarui berhasil'
Check (Test-Path "$dir\Data\penanda.txt") 'data tetap setelah perbarui'

Start-Process "$dir\Uninstall.exe" -ArgumentList '/uninstall', '/silent'
Start-Sleep 15
Check (-not (Test-Path "$dir\AllMonitor.exe")) 'aplikasi terhapus'
Check (-not (Test-Path $key)) 'daftar Windows terhapus'
Check (Test-Path "$dir\Data\penanda.txt") 'data akun tidak ikut terhapus'
Write-Host 'LULUS INSTALLER'
