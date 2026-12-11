$ErrorActionPreference = 'Stop'
$runner = Join-Path $PSScriptRoot '..\Test-All.ps1'
$ast = [System.Management.Automation.Language.Parser]::ParseFile($runner, [ref]$null, [ref]$null)
$recovery = $ast.Find({ param($node)
    $node -is [System.Management.Automation.Language.FunctionDefinitionAst] -and $node.Name -eq 'Restart-PhoneTestEmulator'
}, $true)
if (-not $recovery) { throw 'Emulator recovery function was not found.' }
Invoke-Expression $recovery.Extent.Text
$selectedDevice = 'emulator-5554'
$phoneAvdName = 'User_p10'
$testReportDirectory = $PSScriptRoot
$adb = 'mock-adb'
$script:stopped = @()
$script:launched = 0
$script:ready = 0
$script:awake = 0
$script:ownerName = 'qemu-system-x86_64.exe'
$script:ownerCommand = 'emulator.exe -avd User_p10 -port 5554'
$script:portHasOwner = $true
$script:rebootFails = $true
$devicePinReady = $true
$script:credentialRepairs = 0
function Invoke-TestAdb {
    if ($args -contains 'reboot' -and $script:rebootFails) { throw 'Simulated unresponsive emulator' }
    $global:LASTEXITCODE = 0
    if ($args -contains 'clear') { 'Lock credential cleared' }
    if ($args -contains 'set-pin') { $script:credentialRepairs++; "Pin set to '246810'" }
}
function Start-Sleep { param($Milliseconds, $Seconds) }
function Get-NetTCPConnection { param($LocalPort, $State, $ErrorAction)
    if ($LocalPort -ne 5554) { throw 'Recovery selected the wrong emulator port.' }
    if ($script:portHasOwner) { [pscustomobject]@{ OwningProcess = 1234 } }
}
function Get-CimInstance { param($ClassName, $Filter)
    if (-not $script:portHasOwner -and $Filter -eq "Name = 'qemu-system-x86_64.exe'") { return }
    if ($Filter -ne 'ProcessId = 1234') { throw 'Recovery selected the wrong process.' }
    [pscustomobject]@{ Name = $script:ownerName; CommandLine = $script:ownerCommand; ProcessId = 1234 }
}
function Stop-Process { param($Id, [switch]$Force) $script:stopped += $Id }
function Start-Process {
    param($FilePath, $ArgumentList, $WindowStyle, [switch]$PassThru, $RedirectStandardOutput, $RedirectStandardError)
    if ($ArgumentList[1] -ne 'User_p10' -or $ArgumentList[3] -ne 5554 -or $WindowStyle -ne 'Hidden' -or $ArgumentList -notcontains 'swiftshader' -or $ArgumentList -notcontains '-Vulkan') { throw 'Incorrect recovery launch.' }
    $script:launched++
    [pscustomobject]@{ Id = 5678 }
}
function Wait-ForAndroidPackageManager { param($Adb, $Serial, $TimeoutSeconds)
    if ($Serial -ne 'emulator-5554' -or $TimeoutSeconds -ne 120) { throw 'Incorrect readiness target.' }
    $script:ready++
}
function Ensure-DeviceAwake { $script:awake++ }
Restart-PhoneTestEmulator
if ($script:stopped.Count -ne 1 -or $script:stopped[0] -ne 1234 -or $script:launched -ne 1 -or $script:ready -ne 1 -or $script:awake -ne 1 -or $script:credentialRepairs -ne 1) {
    throw 'Recovery did not restart and prepare exactly the selected emulator.'
}
foreach ($case in @('foreign-process', 'different-avd', 'physical-device')) {
    $script:ownerName = if ($case -eq 'foreign-process') { 'other.exe' } else { 'qemu-system-x86_64.exe' }
    $script:ownerCommand = if ($case -eq 'different-avd') { 'emulator.exe -avd Staff_p10 -port 5554' } else { 'emulator.exe -avd User_p10 -port 5554' }
    $selectedDevice = if ($case -eq 'physical-device') { 'physical-device' } else { 'emulator-5554' }
    $rejected = $false
    try { Restart-PhoneTestEmulator } catch { $rejected = $true }
    if (-not $rejected -or $script:stopped.Count -ne 1 -or $script:launched -ne 1) { throw "Unsafe recovery was not rejected: $case" }
}
Write-Output 'PASS: selected-emulator restart, readiness, wake, and rejection of foreign targets.'
$selectedDevice = 'emulator-5554'
$script:ownerName = 'qemu-system-x86_64.exe'
$script:ownerCommand = 'emulator.exe -avd User_p10 -port 5554'
$script:rebootFails = $false
Restart-PhoneTestEmulator
if ($script:stopped.Count -ne 1 -or $script:launched -ne 1 -or $script:ready -ne 2 -or $script:awake -ne 2 -or $script:credentialRepairs -ne 1) {
    throw 'Normal reboot did not preserve the emulator process and prepare the device.'
}
Write-Output 'PASS: healthy emulators use a normal Android reboot without killing the process.'
$script:portHasOwner = $false
Restart-PhoneTestEmulator
if ($script:stopped.Count -ne 1 -or $script:launched -ne 2 -or $script:ready -ne 3 -or $script:awake -ne 3 -or $script:credentialRepairs -ne 2) {
    throw 'An exited emulator was not relaunched with a repaired test credential.'
}
Write-Output 'PASS: an exited emulator is relaunched without touching unrelated processes.'

# Reproduce the real cold-boot race: the lock screen reports its old state for a poll.
$wake = $ast.Find({ param($node)
    $node -is [System.Management.Automation.Language.FunctionDefinitionAst] -and $node.Name -eq 'Ensure-DeviceAwake'
}, $true)
Invoke-Expression $wake.Extent.Text
$selectedDevice = 'emulator-5554'
$devicePinReady = $true
$script:policyReads = 0
$script:sleeps = 0
$script:enteredPin = $false
function Invoke-TestAdb {
    $command = $args -join ' '
    if ($command -like '*shell dumpsys window policy') {
        $script:policyReads++
        if ($script:policyReads -lt 3) { 'showing=true' } else { 'showing=false' }
    } elseif ($command -like '*shell dumpsys power') { 'mWakefulness=Awake' }
    elseif ($command -like '*shell input text 246810') { $script:enteredPin = $true }
}
function Start-Sleep { param($Milliseconds) $script:sleeps++ }
Ensure-DeviceAwake
if ($script:policyReads -ne 3 -or $script:sleeps -ne 2 -or -not $script:enteredPin) {
    throw 'Wake preparation did not wait for asynchronous keyguard dismissal.'
}
Write-Output 'PASS: asynchronous keyguard dismissal is polled before starting instrumentation.'

$script:powerReads = 0
$script:wakeRequests = 0
function Invoke-TestAdb {
    $command = $args -join ' '
    if ($command -like '*shell dumpsys window policy') { 'showing=false' }
    elseif ($command -like '*shell dumpsys power') {
        $script:powerReads++
        if ($script:powerReads -eq 1) { 'mWakefulness=Asleep' } else { 'mWakefulness=Awake' }
    } elseif ($command -like '*shell input keyevent KEYCODE_WAKEUP') { $script:wakeRequests++ }
}
Ensure-DeviceAwake
if ($script:powerReads -ne 2 -or $script:wakeRequests -ne 2) { throw 'An ignored early wake request was not retried.' }
Write-Output 'PASS: ignored wake events are retried while Android finishes starting.'
