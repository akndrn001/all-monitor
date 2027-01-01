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

function Leftovers {
  $found = @()
  foreach ($x in @($dir, $key, "$env:TEMP\AllMonitor-copot.exe",
      "$([Environment]::GetFolderPath('Programs'))\All Monitor.lnk", "$([Environment]::GetFolderPath('DesktopDirectory'))\All Monitor.lnk")) {
    if (Test-Path $x) { $found += $x }
  }
  return $found
}

# copot sambil menyimpan data
Start-Process "$dir\Uninstall.exe" -ArgumentList '/uninstall', '/silent'
Start-Sleep 20
Check (-not (Test-Path "$dir\AllMonitor.exe")) 'aplikasi terhapus'
Check (-not (Test-Path $key)) 'daftar Windows terhapus'
Check (Test-Path "$dir\Data\penanda.txt") 'data disimpan bila diminta'
Check (-not (Test-Path "$env:TEMP\AllMonitor-copot.exe")) 'salinan sementara terhapus'

# pasang lagi, lalu copot bersih lewat jendela copot
$u = Start-Process $Setup -ArgumentList '/silent', "/dir=$dir" -PassThru -Wait
Check ($u.ExitCode -eq 0) 'pasang lagi berhasil'
Check ((Get-ItemProperty $key).InstallLocation -eq $dir) 'pasang lagi di folder yang sama'
Check (Test-Path "$dir\Data\penanda.txt") 'data lama dipakai lagi'
Remove-Item "$dir\Data\penanda.txt"
$a = Start-Process "$dir\AllMonitor.exe" -PassThru; Start-Sleep 10
$a.CloseMainWindow() | Out-Null; Start-Sleep 3
Start-Process "$dir\Uninstall.exe" -ArgumentList '/uninstall'
Start-Sleep 8
Shot 'i4-copot'
$c = Get-Process AllMonitor-copot
$w = [System.Windows.Automation.AutomationElement]::FromHandle($c.MainWindowHandle)
Press $w 'copot'
Start-Sleep 20
Shot 'i5-dicopot'
Press $w 'copot'   # tombol "Selesai"
Start-Sleep 10
$left = Leftovers
if ($left) { Get-ChildItem $dir -Recurse -ErrorAction SilentlyContinue | Select-Object -First 30 -ExpandProperty FullName | Write-Host }
Check (-not $left) "tidak ada sisa ($($left -join ', '))"
Write-Host 'LULUS INSTALLER'
