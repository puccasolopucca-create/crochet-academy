# Builds Crochet Academy 1.0.1 signed with the YOUNES keystore.
# The passwords are typed here only; they are not saved anywhere.
Set-Location $PSScriptRoot
$ks = "C:\Users\youne\Desktop\ALL WORK\APPS\YOUNES"
$keytool = "keytool"
if ($env:JAVA_HOME -and (Test-Path "$env:JAVA_HOME\bin\keytool.exe")) { $keytool = "$env:JAVA_HOME\bin\keytool.exe" }
function Plain($s) { [Runtime.InteropServices.Marshal]::PtrToStringAuto([Runtime.InteropServices.Marshal]::SecureStringToBSTR($s)) }

$sp = Plain (Read-Host "Mot de passe du keystore YOUNES" -AsSecureString)
$list = & $keytool -list -keystore $ks -storepass $sp 2>&1
$alias = $null
foreach ($line in $list) { if ("$line" -match '^([^,]+),.*PrivateKeyEntry') { $alias = $Matches[1].Trim(); break } }
if (-not $alias) { Write-Host "Mot de passe incorrect (ou keystore illisible)."; "EXIT=2" | Out-File update_build_log.txt; exit 2 }
Write-Host "Cle trouvee: $alias"
$kp = Plain (Read-Host "Mot de passe de la cle (Entree = le meme)" -AsSecureString)
if ([string]::IsNullOrEmpty($kp)) { $kp = $sp }

"signing with alias $alias" | Out-File update_build_log.txt
& .\gradlew.bat :app:testDebugUnitTest :app:bundleRelease :app:assembleRelease --console=plain `
  "-Pandroid.injected.signing.store.file=$ks" `
  "-Pandroid.injected.signing.store.password=$sp" `
  "-Pandroid.injected.signing.key.alias=$alias" `
  "-Pandroid.injected.signing.key.password=$kp" 2>&1 | Out-File -Append update_build_log.txt
$code = $LASTEXITCODE
if ($code -eq 0) { Copy-Item app\build\outputs\bundle\release\app-release.aab ..\CrochetAcademy-1.0.2.aab -Force }
"EXIT=$code" | Out-File -Append update_build_log.txt
if ($code -eq 0) {
  Write-Host "Test de l'application sur l'emulateur..."
  $sdk = "$env:LOCALAPPDATA\Android\Sdk"; $adb = "$sdk\platform-tools\adb.exe"
  New-Item -ItemType Directory -Force shots | Out-Null
  Start-Process "$sdk\emulator\emulator.exe" -ArgumentList "-avd ads_test -no-snapshot-save"
  & $adb wait-for-device
  do { Start-Sleep 3; $b = (& $adb shell getprop sys.boot_completed).Trim() } while ($b -ne "1")
  Start-Sleep 5
  & $adb install -r app\build\outputs\apk\release\app-release.apk 2>&1 | Out-File shots\test_log.txt
  & $adb logcat -c
  & $adb shell monkey -p com.crochetacademy.app -c android.intent.category.LAUNCHER 1 | Out-Null
  Start-Sleep 6
  $i = 0
  foreach ($x in @(0, 108, 324, 540, 756, 972)) {
    if ($x -gt 0) { & $adb shell input tap $x 2290; Start-Sleep 3 }
    & $adb shell screencap -p /sdcard/s.png; & $adb pull /sdcard/s.png "shots\tab$i.png" | Out-Null; $i++
  }
  & $adb shell input tap 540 900; Start-Sleep 3
  & $adb shell screencap -p /sdcard/s.png; & $adb pull /sdcard/s.png "shots\detail.png" | Out-Null
  & $adb logcat -d -b crash 2>&1 | Out-File -Append shots\test_log.txt
  "TEST_DONE" | Out-File -Append shots\test_log.txt
}
Write-Host "Termine (EXIT=$code). Vous pouvez fermer cette fenetre."
