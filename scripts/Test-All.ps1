param(
    [switch]$WithDeviceTests,
    [switch]$WithCoverage,
    [switch]$DeviceTestsOnly,
    [switch]$KeepGoing,
    [string]$WearDeviceSerial = "",
    [switch]$SkipFirebaseRules,
    [string]$DeviceSerial = "",
    [string]$ResumeDeviceTest = ""
)

$ErrorActionPreference = "Stop"
if ($DeviceTestsOnly -and -not $WithDeviceTests) { throw "Use -WithDeviceTests with -DeviceTestsOnly." }
if ($WearDeviceSerial -and -not $WithDeviceTests) { throw "Use -WithDeviceTests with -WearDeviceSerial." }
if ($ResumeDeviceTest -and -not ($WithDeviceTests -and $DeviceTestsOnly)) {
    throw "Use -WithDeviceTests -DeviceTestsOnly with -ResumeDeviceTest."
}
. (Join-Path $PSScriptRoot 'Test-Adb.ps1')
$testRunMutex = [System.Threading.Mutex]::new($false, "Local\OliveBranch.F26_D1.TestAll")
$ownsTestRunMutex = $false
try {
    try {
        $ownsTestRunMutex = $testRunMutex.WaitOne(0)
    } catch [System.Threading.AbandonedMutexException] {
        $ownsTestRunMutex = $true
    }
    if (-not $ownsTestRunMutex) {
        throw "Another test-all run is already active. Wait for it to finish before starting a new run."
    }

# Node warns when both color controls are inherited from the launching terminal. Keep the explicit
# FORCE_COLOR preference and remove the contradictory opt-out for all child npm/Playwright runs.
if ($env:FORCE_COLOR -and $env:NO_COLOR) { Remove-Item Env:NO_COLOR }
$projectRoot = Split-Path -Parent $PSScriptRoot
$completedChecks = [System.Collections.Generic.List[string]]::new()
$deviceFailures = [System.Collections.Generic.List[string]]::new()
$failedChecks = [System.Collections.Generic.List[string]]::new()
$coverageFailures = [System.Collections.Generic.List[string]]::new()
$script:lastCheckPassed = $true
$gradleKeepGoing = @(if ($KeepGoing) { "--continue" })
$testReportDirectory = Join-Path $projectRoot "build\reports"
New-Item -ItemType Directory -Force -Path $testReportDirectory | Out-Null
if (-not $DeviceTestsOnly) {
Remove-Item -LiteralPath (Join-Path $projectRoot "app\build\test-results\testDebugUnitTest") -Recurse -Force -ErrorAction SilentlyContinue
Remove-Item -LiteralPath (Join-Path $projectRoot "wear\build\test-results\testDebugUnitTest") -Recurse -Force -ErrorAction SilentlyContinue
}
@(
    "current-test-check.txt",
    "failed-test-check.txt",
    "failed-test-output.txt",
    "completed-test-checks.txt",
    "web-unit-tests.xml",
    "web-browser-tests.xml",
    "functions-tests.xml",
    "firebase-rules-tests.xml"
) | ForEach-Object {
    if (-not $DeviceTestsOnly -or $_ -notlike "*.xml") {
        Remove-Item -LiteralPath (Join-Path $testReportDirectory $_) -Force -ErrorAction SilentlyContinue
    }
}
if (-not $ResumeDeviceTest) {
    Remove-Item -LiteralPath (Join-Path $testReportDirectory "device-ui-tests") -Recurse -Force -ErrorAction SilentlyContinue
}
$androidJava = "C:\Program Files\Android\Android Studio\jbr"
if (Test-Path -LiteralPath $androidJava) {
    $env:JAVA_HOME = $androidJava
    $env:Path = "$androidJava\bin;$env:Path"
}

$nodePath = "C:\Program Files\nodejs"
if (Test-Path -LiteralPath (Join-Path $nodePath "npm.cmd")) {
    # Firebase 13 requires Node 24.12 or newer. Prefer the supported system install even when
    # an older Node/npm pair appears earlier in the caller's PATH.
    $env:Path = "$nodePath;$env:Path"
} elseif (-not (Get-Command npm -ErrorAction SilentlyContinue)) {
    $nodeDirs = @(
        "C:\Program Files\nodejs",
        "${env:ProgramFiles(x86)}\nodejs",
        "$env:APPDATA\npm",
        "$env:LOCALAPPDATA\npm"
    )
    foreach ($dir in $nodeDirs) {
        if ($dir -and (Test-Path -LiteralPath $dir)) {
            $env:Path = "$dir;$env:Path"
        }
    }
}

# Firebase's bundled Storage rules runtime still calls APIs that produce
# terminal-deprecation warnings on Java 25. Use Java 21 for the emulator when
# it is available, while leaving Android/Gradle on Android Studio's JDK.
$firebaseJava = $env:OLIVE_FIREBASE_JAVA_HOME
if (-not $firebaseJava) {
    $firebaseJavaBase = Join-Path $env:LOCALAPPDATA "OliveTools\MicrosoftJDK21"
    $firebaseJava = Get-ChildItem -LiteralPath $firebaseJavaBase -Directory -ErrorAction SilentlyContinue |
        Where-Object { Test-Path -LiteralPath (Join-Path $_.FullName "bin\java.exe") } |
        Select-Object -First 1 -ExpandProperty FullName
}
if ($firebaseJava -and -not (Test-Path -LiteralPath (Join-Path $firebaseJava "bin\java.exe"))) {
    Write-Warning "OLIVE_FIREBASE_JAVA_HOME does not contain bin\java.exe; Firebase tests will use the current JDK."
    $firebaseJava = $null
}
if (-not $firebaseJava) {
    $gradleHome = $env:GRADLE_USER_HOME
    if (-not $gradleHome) { $gradleHome = Join-Path $env:USERPROFILE ".gradle" }
    $cachedJdks = Get-ChildItem -LiteralPath (Join-Path $gradleHome "jdks") -Directory -ErrorAction SilentlyContinue
    $firebaseJava = @($env:JAVA_HOME) + @($cachedJdks | Select-Object -ExpandProperty FullName) |
        Where-Object {
            if (-not $_ -or -not (Test-Path -LiteralPath (Join-Path $_ "bin/java.exe"))) { return $false }
            $releaseFile = Join-Path $_ "release"
            if (-not (Test-Path -LiteralPath $releaseFile)) { return $false }
            $version = Select-String -LiteralPath $releaseFile -Pattern '^JAVA_VERSION="(\d+)' | Select-Object -First 1
            $version -and [int]$version.Matches[0].Groups[1].Value -ge 21
        } | Select-Object -First 1
}

# Avoid the Windows Store python.exe alias in WindowsApps when a real Python install exists.
$pythonExe = @(Get-Command python, python3 -CommandType Application -ErrorAction SilentlyContinue |
    Where-Object { $_.Source -and $_.Source -notlike '*\WindowsApps\*' } |
    Select-Object -ExpandProperty Source) | Select-Object -First 1
if (-not $pythonExe) {
    $pythonExe = @(
        "$env:LOCALAPPDATA\Programs\Python\Python*\python.exe",
        "C:\Python*\python.exe",
        "C:\Program Files\Python*\python.exe"
    ) | ForEach-Object { Get-Item $_ -ErrorAction SilentlyContinue } |
        Sort-Object FullName -Descending |
        Select-Object -First 1 -ExpandProperty FullName
}
if (-not $pythonExe) { $pythonExe = "python" }

function Invoke-Checked {
    param(
        [string]$Label,
        [scriptblock]$Command,
        [switch]$AlwaysThrow
    )
    Write-Host "`n== $Label ==" -ForegroundColor Green
    Set-Content -LiteralPath (Join-Path $testReportDirectory "current-test-check.txt") -Value $Label
    $script:lastCheckPassed = $false
    $global:LASTEXITCODE = 0
    $failureCode = 0
    $failureMessage = $null
    try {
        & $Command
        if ($LASTEXITCODE -ne 0) {
            $failureCode = $LASTEXITCODE
            $failureMessage = "$Label failed with exit code $failureCode."
        }
    } catch {
        $failureCode = if ($LASTEXITCODE -ne 0) { $LASTEXITCODE } else { 1 }
        $failureMessage = "$Label failed: $($_.Exception.Message)"
    }
    if ($failureMessage) {
        Set-Content -LiteralPath (Join-Path $testReportDirectory "failed-test-check.txt") -Value "$Label|$failureCode"
        $script:lastCheckPassed = $false
        if ($KeepGoing -and -not $AlwaysThrow) {
            Write-Warning $failureMessage
            $failedChecks.Add($failureMessage)
            return
        }
        throw $failureMessage
    }
    $completedChecks.Add($Label)
    $script:lastCheckPassed = $true
}

function Initialize-TestDependencies {
    param([string]$Label)
    if (Test-Path -LiteralPath "node_modules") {
        & npm.cmd ls --depth=0 --silent *> $null
        if ($LASTEXITCODE -eq 0) { return $true }
    }
    Invoke-Checked $Label { & npm.cmd ci }
    return $script:lastCheckPassed
}

function Wait-ForAndroidPackageManager {
    param(
        [string]$Adb,
        [string]$Serial,
        [int]$TimeoutSeconds = 60
    )
    Invoke-TestAdb -s $Serial wait-for-device | Out-Null
    $deadline = (Get-Date).AddSeconds($TimeoutSeconds)
    do {
        $booted = ((Invoke-TestAdb -s $Serial shell getprop sys.boot_completed 2>&1) -join "`n").Trim()
        $packageManager = ((Invoke-TestAdb -s $Serial shell pm path android 2>&1) -join "`n").Trim()
        if ($booted -eq "1" -and $packageManager -match '^package:') { return }
        Start-Sleep -Seconds 2
    } while ((Get-Date) -lt $deadline)
    throw "Android's package manager did not become ready on $Serial within $TimeoutSeconds seconds."
}

function Install-AndroidTestApk {
    param(
        [string]$Label,
        [string]$Adb,
        [string]$Serial,
        [string]$Apk,
        [switch]$TestOnly
    )
    $attemptDetails = [System.Collections.Generic.List[string]]::new()
    for ($attempt = 1; $attempt -le 3; $attempt++) {
        Wait-ForAndroidPackageManager -Adb $Adb -Serial $Serial
        $arguments = @('-s', $Serial, 'install', '--no-streaming', '-r')
        if ($TestOnly) { $arguments += '-t' }
        $arguments += $Apk
        # ADB writes normal push progress to stderr even when installation succeeds. PowerShell 5
        # turns that text into NativeCommandError when the script-wide error mode is Stop, so this
        # call temporarily collects native stderr without treating the progress line as an exception.
        $previousErrorPreference = $ErrorActionPreference
        try {
            $ErrorActionPreference = "Continue"
            $rawOutput = Invoke-TestAdb @arguments 2>&1
            $exitCode = $LASTEXITCODE
        } finally {
            $ErrorActionPreference = $previousErrorPreference
        }
        $output = ($rawOutput | ForEach-Object { $_.ToString() }) -join "`n"
        Write-Host $output
        if ($exitCode -eq 0 -and $output -match '(?m)^Success\s*$') { return }
        $attemptDetails.Add("Attempt $attempt (exit code $exitCode):`n$output")
        if ($attempt -lt 3) {
            Write-Warning "$Label failed on attempt $attempt; waiting for the emulator package manager and retrying."
            Start-Sleep -Seconds (2 * $attempt)
        }
    }
    Set-Content -LiteralPath (Join-Path $testReportDirectory "failed-test-output.txt") -Value $attemptDetails -Encoding utf8
    throw "$Label failed after 3 attempts."
}

# Keep each instrumented process's binary execution data; PowerShell text redirection corrupts .ec files.
function Save-DeviceCoverage {
    param([string]$Serial, [string]$Module, [string]$Name)
    $directory = Join-Path $projectRoot "$Module\build\outputs\device-test-coverage"
    New-Item -ItemType Directory -Force -Path $directory | Out-Null
    $process = [System.Diagnostics.Process]::new()
    $process.StartInfo.FileName = $adb
    $process.StartInfo.Arguments = "-s $Serial exec-out run-as com.olive.app cat coverage.ec"
    $process.StartInfo.UseShellExecute = $false
    $process.StartInfo.RedirectStandardOutput = $true
    $process.StartInfo.RedirectStandardError = $true
    $process.StartInfo.CreateNoWindow = $true
    $destination = Join-Path $directory "$Name.ec"
    $partial = "$destination.partial"
    $label = "$Module/$Name on $Serial"
    Set-Content -LiteralPath (Join-Path $testReportDirectory "current-test-check.txt") -Value "Pull device coverage for $label"
    try {
        [void]$process.Start()
        $stderr = $process.StandardError.ReadToEndAsync()
        $stream = [System.IO.File]::Create($partial)
        try {
            $copy = $process.StandardOutput.BaseStream.CopyToAsync($stream)
            if (-not $process.WaitForExit(30000)) {
                throw "ADB timed out while pulling device coverage for $label."
            }
            if (-not $copy.Wait(5000) -or -not $stderr.Wait(5000)) {
                throw "ADB did not finish writing device coverage for $label."
            }
        } finally {
            if (-not $process.HasExited) { $process.Kill() }
            $stream.Dispose()
        }
        if ($process.ExitCode -ne 0 -or (Get-Item -LiteralPath $partial).Length -eq 0) {
            throw "No device coverage produced for ${label}: $($stderr.Result)"
        }
        Move-Item -LiteralPath $partial -Destination $destination -Force
    } catch {
        Set-Content -LiteralPath (Join-Path $testReportDirectory "failed-test-check.txt") -Value "Pull device coverage for $label|1"
        throw
    } finally {
        $process.Dispose()
        if (Test-Path -LiteralPath $partial) { Remove-Item -LiteralPath $partial -Force }
    }
}
if ($WithCoverage -and $WithDeviceTests -and -not $ResumeDeviceTest) {
    foreach ($module in @("app", "wear")) {
        $directory = Join-Path $projectRoot "$module\build\outputs\device-test-coverage"
        if (Test-Path -LiteralPath $directory) {
            Get-ChildItem -LiteralPath $directory -Filter "*.ec" -File | Remove-Item -Force
        }
    }
}

if (-not $DeviceTestsOnly) {
Set-Location -LiteralPath $projectRoot
Invoke-Checked "Android and Wear unit tests, APKs, UI-test APK, and lint" {
    $phoneUnitTask = if ($WithCoverage) { ":app:createDebugUnitTestCoverageReport" } else { ":app:testDebugUnitTest" }
    $wearUnitTask = if ($WithCoverage) { ":wear:createDebugUnitTestCoverageReport" } else { ":wear:testDebugUnitTest" }
    & ".\gradlew.bat" @gradleKeepGoing $phoneUnitTask $wearUnitTask "-PoliveLocalTest=$($WithDeviceTests.ToString().ToLowerInvariant())" "-PoliveDeviceCoverage=$($WithCoverage -and $WithDeviceTests)" :app:assembleDebug :wear:assembleDebug :app:assembleDebugAndroidTest :app:lintDebug :wear:lintDebug checkArchitecture
}
$missingArtifacts = @(
    "$projectRoot\app\build\outputs\apk\debug\app-debug.apk",
    "$projectRoot\app\build\outputs\apk\androidTest\debug\app-debug-androidTest.apk",
    "$projectRoot\app\build\reports\lint-results-debug.html",
    "$projectRoot\wear\build\outputs\apk\debug\wear-debug.apk",
    "$projectRoot\wear\build\reports\lint-results-debug.html"
) | Where-Object { -not (Test-Path -LiteralPath $_) }
if ($missingArtifacts.Count -gt 0) {
    $artifactMessage = "Required test artifact was not created: $($missingArtifacts -join ', ')"
    if ($KeepGoing) {
        Write-Warning $artifactMessage
        $failedChecks.Add($artifactMessage)
    } else {
        throw $artifactMessage
    }
} else {
    $completedChecks.Add("Required Android artifacts created")
}

Push-Location -LiteralPath "$projectRoot\web"
try {
    if (Initialize-TestDependencies "Install web dependencies") {
        if ($WithCoverage) { Invoke-Checked "Web unit tests and coverage" { & npm.cmd run test:coverage } }
        else { Invoke-Checked "Web unit tests" { & npm.cmd test } }
        Invoke-Checked "Web production build" { & npm.cmd run build }
        if ($WithCoverage) { Invoke-Checked "Web browser and accessibility tests with coverage" { & npm.cmd run test:e2e:coverage } }
        else { Invoke-Checked "Web browser and accessibility tests" { & npm.cmd run test:e2e } }
    }
} finally { Pop-Location }

Push-Location -LiteralPath "$projectRoot\functions"
try {
    if (Initialize-TestDependencies "Install Cloud Functions dependencies") {
        if ($WithCoverage) { Invoke-Checked "Cloud Functions unit tests and coverage" { & npm.cmd run test:coverage } }
        else { Invoke-Checked "Cloud Functions unit tests" { & npm.cmd test } }
        Invoke-Checked "Cloud Functions dependency audit" { & npm.cmd audit --omit=dev }
    }
} finally { Pop-Location }

if (-not $SkipFirebaseRules) {
    Push-Location -LiteralPath "$projectRoot\firebase"
    $previousJavaHome = $env:JAVA_HOME
    $previousPath = $env:Path
    $previousNoGceCheck = $env:NO_GCE_CHECK
    $previousNodeNoWarnings = $env:NODE_NO_WARNINGS
    try {
        if ($firebaseJava) {
            $env:JAVA_HOME = $firebaseJava
            $env:Path = "$firebaseJava\bin;$previousPath"
            Write-Host "Using Java from $firebaseJava for Firebase emulator tests" -ForegroundColor Cyan
        }
        # Emulator tests are always local and must not probe cloud VM metadata endpoints.
        $env:NO_GCE_CHECK = "true"
        # The Admin SDK probes VM metadata as a fallback during intentionally offline emulator
        # tests. Keep that expected failed probe from surfacing as a Node process warning.
        $env:NODE_NO_WARNINGS = "1"
        if (Initialize-TestDependencies "Install Firebase test dependencies") {
            Invoke-Checked "Firebase rules and callable integration tests" { & npm.cmd run test:all }
        }
    } finally {
        $env:JAVA_HOME = $previousJavaHome
        $env:Path = $previousPath
        $env:NO_GCE_CHECK = $previousNoGceCheck
        $env:NODE_NO_WARNINGS = $previousNodeNoWarnings
        Pop-Location
    }
}

}

if ($WithDeviceTests) {
    Set-Location -LiteralPath $projectRoot
    $adb = Join-Path $env:LOCALAPPDATA "Android\Sdk\platform-tools\adb.exe"
    if (-not (Test-Path -LiteralPath $adb)) { $adb = "adb.exe" }
    $deviceReportDirectory = Join-Path $testReportDirectory "device-ui-tests"
    New-Item -ItemType Directory -Force -Path $deviceReportDirectory | Out-Null
    $coverageArguments = if ($WithCoverage) { @("-e", "coverage", "true", "-e", "coverageFile", "/data/user/0/com.olive.app/coverage.ec") } else { @() }
    $selectedDevice = $null

    function Save-DeviceTestResult {
        param(
            [string]$TestCase,
            [ValidateSet("PASSED", "FAILED", "SKIPPED")][string]$Status,
            [string]$Output = "",
            [double]$DurationSeconds = 0
        )
        $separator = $TestCase.LastIndexOf('#')
        $className = if ($separator -ge 0) { $TestCase.Substring(0, $separator) } else { $TestCase }
        $testName = if ($separator -ge 0) { $TestCase.Substring($separator + 1) } else { $TestCase }
        $document = [System.Xml.XmlDocument]::new()
        $suite = $document.CreateElement("testsuite")
        $suite.SetAttribute("name", "Android device UI")
        $suite.SetAttribute("tests", "1")
        $suite.SetAttribute("failures", $(if ($Status -eq "FAILED") { "1" } else { "0" }))
        $suite.SetAttribute("skipped", $(if ($Status -eq "SKIPPED") { "1" } else { "0" }))
        [void]$document.AppendChild($suite)
        $case = $document.CreateElement("testcase")
        $case.SetAttribute("classname", $className)
        $case.SetAttribute("name", $testName)
        $case.SetAttribute("time", $DurationSeconds.ToString("0.000", [Globalization.CultureInfo]::InvariantCulture))
        [void]$suite.AppendChild($case)
        if ($Status -eq "FAILED") {
            $failure = $document.CreateElement("failure")
            $failure.SetAttribute("message", "Android device UI test failed or its instrumentation process crashed.")
            $failure.InnerText = $Output -replace '[^\x09\x0A\x0D\x20-\uD7FF\uE000-\uFFFD]', ''
            [void]$case.AppendChild($failure)
        } elseif ($Status -eq "SKIPPED") {
            $skipped = $document.CreateElement("skipped")
            $skipped.SetAttribute("message", $Output)
            [void]$case.AppendChild($skipped)
        }
        $fileName = ($TestCase -replace '[^A-Za-z0-9_.-]', '_') + ".xml"
        $document.Save((Join-Path $deviceReportDirectory $fileName))
    }

    # Android 17 can crash its activity transaction handler after several Compose activity
    # replacements in one instrumentation process. Isolating methods removes shared activity
    # state and tells developers exactly which workflow needs attention.
    $deviceTestCases = Get-ChildItem -LiteralPath "$projectRoot\app\src\androidTest\java" -Recurse -Filter "*Test.kt" |
        ForEach-Object {
            $source = Get-Content -LiteralPath $_.FullName -Raw
            $packageMatch = [regex]::Match($source, '(?m)^package\s+([\w.]+)')
            $classMatch = [regex]::Match($source, '(?m)^class\s+(\w+Test)\b')
            if ($packageMatch.Success -and $classMatch.Success) {
                [regex]::Matches($source, '@Test\s+fun\s+(\w+)\s*\(') | ForEach-Object {
                    "$($packageMatch.Groups[1].Value).$($classMatch.Groups[1].Value)#$($_.Groups[1].Value)"
                }
            }
        } | Sort-Object @{ Expression = { if ($_ -like '*FirstRunLocationPermissionUiTest*') { 0 } else { 1 } } }, @{ Expression = { $_ } }
    if ($deviceTestCases.Count -eq 0) { throw "No Android device test methods were found." }
    if ($ResumeDeviceTest) {
        $resumeIndex = [array]::IndexOf(@($deviceTestCases), $ResumeDeviceTest)
        if ($resumeIndex -lt 0) { throw "Resume test was not found: $ResumeDeviceTest" }
        for ($index = 0; $index -lt $resumeIndex; $index++) {
            $previousTest = $deviceTestCases[$index]
            $resultPath = Join-Path $deviceReportDirectory (($previousTest -replace '[^A-Za-z0-9_.-]', '_') + '.xml')
            if (-not (Test-Path -LiteralPath $resultPath)) { throw "Cannot resume: missing prior result for $previousTest" }
            [xml]$previousResult = Get-Content -LiteralPath $resultPath -Raw
            if ([int]$previousResult.testsuite.failures -gt 0) { $deviceFailures.Add($previousTest) }
        }
        $completedChecks.Add("Preserved $resumeIndex earlier Android device test results")
        $deviceTestCases = @($deviceTestCases | Select-Object -Skip $resumeIndex)
        Write-Host "Resuming at $ResumeDeviceTest ($($deviceTestCases.Count) phone tests remaining)." -ForegroundColor Cyan
    }

    try {
        $readyDevices = @(Invoke-TestAdb devices | Select-Object -Skip 1 | ForEach-Object {
            if ($_ -match '^(\S+)\s+device$') { $matches[1] }
        })
        if ($readyDevices.Count -eq 0) { throw "No unlocked Android device or running emulator is available." }
        if ($DeviceSerial) {
            if ($DeviceSerial -notin $readyDevices) { throw "Device '$DeviceSerial' is not available. Run 'adb devices' to see valid serials." }
            $selectedDevice = $DeviceSerial
        } else {
            $selectedDevice = @($readyDevices | Where-Object { $_ -like 'emulator-*' } | Select-Object -First 1)[0]
            if (-not $selectedDevice) {
                throw "Android device tests require a disposable emulator. No running emulator was found."
            }
        }
        $isEmulator = ((Invoke-TestAdb -s $selectedDevice shell getprop ro.kernel.qemu 2>&1) -join "`n").Trim()
        if ($isEmulator -ne '1') {
            throw "Android device tests are blocked on physical phones. Select a disposable emulator."
        }
        Write-Host "Using Android device: $selectedDevice" -ForegroundColor Cyan
        $phoneAvdName = @(Invoke-TestAdb -s $selectedDevice emu avd name |
            ForEach-Object { $_.Trim() } | Where-Object { $_ -and $_ -ne 'OK' })[0]
        function Restart-PhoneTestEmulator {
            $serialMatch = [regex]::Match($selectedDevice, '^emulator-(\d+)$')
            if (-not $serialMatch.Success -or $phoneAvdName -notmatch '^[A-Za-z0-9_.-]+$') {
                throw "Cannot safely identify the disposable phone emulator for recovery."
            }
            $phonePort = [int]$serialMatch.Groups[1].Value
            # Resolve the listener rather than guessing a PID or touching other running emulators.
            $ownerIds = @(Get-NetTCPConnection -LocalPort $phonePort -State Listen -ErrorAction SilentlyContinue |
                Select-Object -ExpandProperty OwningProcess -Unique)
            if ($ownerIds.Count -gt 1) { throw "Could not identify the owner of emulator port $phonePort." }
            $owner = $null
            $avdPattern = '(?:^|\s)-avd\s+"?' + [regex]::Escape($phoneAvdName) + '"?(?:\s|$)'
            if ($ownerIds.Count -eq 1) {
            $owner = Get-CimInstance Win32_Process -Filter "ProcessId = $($ownerIds[0])"
            if ($owner.Name -ne 'qemu-system-x86_64.exe' -or $owner.CommandLine -notmatch $avdPattern) {
                throw "Port $phonePort is not owned by the expected test AVD $phoneAvdName."
            }
            } else {
                $otherInstance = Get-CimInstance Win32_Process -Filter "Name = 'qemu-system-x86_64.exe'" |
                    Where-Object { $_.CommandLine -match $avdPattern }
                if ($otherInstance) { throw "The test AVD $phoneAvdName is running on another port." }
            }
            if ($owner) {
            try {
                Write-Host "Restarting Android on $selectedDevice before continuing device tests." -ForegroundColor Cyan
                Invoke-TestAdb -s $selectedDevice reboot | Out-Null
                if ($LASTEXITCODE -ne 0) { throw "ADB could not request a normal reboot." }
                Start-Sleep -Seconds 3
                Wait-ForAndroidPackageManager -Adb $adb -Serial $selectedDevice -TimeoutSeconds 120
                Ensure-DeviceAwake
                return
            } catch {
                Write-Warning "Normal reboot failed: $($_.Exception.Message)"
            }
            }
            Write-Warning "Cold-starting $phoneAvdName on $selectedDevice to recover Android test services."
            if ($owner) { Stop-Process -Id $owner.ProcessId -Force }
            $emulatorExe = Join-Path $env:LOCALAPPDATA 'Android\Sdk\emulator\emulator.exe'
            $launch = Start-Process -FilePath $emulatorExe -ArgumentList @(
                '-avd', $phoneAvdName, '-port', $phonePort, '-no-snapshot-load', '-no-snapshot-save',
                '-no-boot-anim', '-no-audio', '-qt-hide-window', '-grpc-use-token',
                '-gpu', 'swiftshader', '-feature', '-Vulkan'
            ) -WindowStyle Hidden -PassThru -RedirectStandardOutput (Join-Path $testReportDirectory 'test-phone-emulator.log') `
                -RedirectStandardError (Join-Path $testReportDirectory 'test-phone-emulator-error.log')
            Wait-ForAndroidPackageManager -Adb $adb -Serial $selectedDevice -TimeoutSeconds 120
            if ($devicePinReady) {
                # The emulator's Gatekeeper state can be lost after a forced power-off even though
                # Keyguard still reports the PIN as configured. Re-enroll the known disposable PIN.
                $clearResult = (Invoke-TestAdb -s $selectedDevice shell locksettings clear --old 246810) -join "`n"
                if ($clearResult -notmatch 'Lock credential cleared|user has no password') {
                    throw "Could not repair the disposable emulator credential after a cold start."
                }
                $setResult = (Invoke-TestAdb -s $selectedDevice shell locksettings set-pin 246810) -join "`n"
                if ($setResult -notmatch "Pin set to '246810'") {
                    throw "Could not re-enroll the disposable emulator PIN after a cold start."
                }
            }
            Ensure-DeviceAwake
        }
        Invoke-Checked "Build Android UI tests" { & ".\gradlew.bat" @gradleKeepGoing -PoliveLocalTest=true "-PoliveDeviceCoverage=$WithCoverage" assembleDebug assembleDebugAndroidTest } -AlwaysThrow
        Wait-ForAndroidPackageManager -Adb $adb -Serial $selectedDevice
        # Remove saved Android tasks as well as app data. Otherwise a previous isolated Compose
        # test can be restored as the starting activity for the next instrumentation run.
        Invoke-TestAdb -s $selectedDevice uninstall com.olive.app.test 2>&1 | Out-Null
        Invoke-TestAdb -s $selectedDevice uninstall com.olive.app 2>&1 | Out-Null
        Invoke-Checked "Install Olive test build" {
            Install-AndroidTestApk -Label "Install Olive test build" -Adb $adb -Serial $selectedDevice -Apk "$projectRoot\app\build\outputs\apk\debug\app-debug.apk"
        } -AlwaysThrow
        Invoke-Checked "Install Olive UI tests" {
            Install-AndroidTestApk -Label "Install Olive UI tests" -Adb $adb -Serial $selectedDevice -Apk "$projectRoot\app\build\outputs\apk\androidTest\debug\app-debug-androidTest.apk" -TestOnly
        } -AlwaysThrow
        $phoneSdk = [int]((Invoke-TestAdb -s $selectedDevice shell getprop ro.build.version.sdk) -join "").Trim()
        # The fitness cover prompts for its step sensor on launch; unrelated UI tests must not see that dialog.
        if ($phoneSdk -ge 29) {
            Invoke-TestAdb -s $selectedDevice shell pm grant com.olive.app android.permission.ACTIVITY_RECOGNITION
            if ($LASTEXITCODE -ne 0) { throw "Could not prepare activity permission for device UI tests." }
        }
        if ($phoneSdk -ge 33) {
            # Notification dialogs are not under test here and can cover replacement Compose content.
            Invoke-TestAdb -s $selectedDevice shell pm grant com.olive.app android.permission.POST_NOTIFICATIONS
            if ($LASTEXITCODE -ne 0) { throw "Could not prepare notification permission for device UI tests." }
        }
        Invoke-TestAdb -s $selectedDevice shell input keyevent KEYCODE_WAKEUP | Out-Null
        Invoke-TestAdb -s $selectedDevice shell wm dismiss-keyguard | Out-Null
        $userState = (Invoke-TestAdb -s $selectedDevice shell dumpsys user 2>&1) -join "`n"
        if ($userState -notmatch 'State: RUNNING_UNLOCKED') {
            throw "The Android test user is locked. Unlock the emulator once with PIN 246810, then rerun the command."
        }
        $pinVerification = (Invoke-TestAdb -s $selectedDevice shell locksettings verify --old 246810 2>&1) -join "`n"
        if ($pinVerification -match 'user has no password') {
            $setPinResult = (Invoke-TestAdb -s $selectedDevice shell locksettings set-pin 246810 2>&1) -join "`n"
            if ($setPinResult -notmatch "Pin set to '246810'") {
                throw "Could not configure test PIN 246810 on disposable emulator ${selectedDevice}: $setPinResult"
            }
            $devicePinReady = $true
        } else {
            $devicePinReady = $pinVerification -match 'Lock credential verified successfully'
        }
        function Ensure-DeviceAwake {
            # Every UI method gets its own instrumentation process. A long suite can let the emulator
            # sleep between methods, which pauses the activity before Compose registers its hierarchy.
            # stayon only applies while powered; a saved AVD can have its virtual charger unplugged.
            Invoke-TestAdb -s $selectedDevice emu power ac on | Out-Null
            Invoke-TestAdb -s $selectedDevice shell svc power stayon true | Out-Null
            $awakeDeadline = (Get-Date).AddSeconds(30)
            $unlockAttempts = 0
            do {
                # Android can ignore an early wake event while System UI is still starting.
                Invoke-TestAdb -s $selectedDevice shell input keyevent KEYCODE_WAKEUP | Out-Null
                Invoke-TestAdb -s $selectedDevice shell wm dismiss-keyguard | Out-Null
                $power = (Invoke-TestAdb -s $selectedDevice shell dumpsys power 2>&1) -join "`n"
                $policy = (Invoke-TestAdb -s $selectedDevice shell dumpsys window policy 2>&1) -join "`n"
                if ($power -match 'mWakefulness=Awake' -and $policy -notmatch 'showing=true') { return }
                if ($policy -match 'showing=true') {
                    Invoke-TestAdb -s $selectedDevice shell input swipe 540 1900 540 500 250 | Out-Null
                    Start-Sleep -Milliseconds 1000
                    $policy = (Invoke-TestAdb -s $selectedDevice shell dumpsys window policy 2>&1) -join "`n"
                    if ($devicePinReady -and $unlockAttempts -lt 3 -and $policy -match 'showing=true') {
                        Invoke-TestAdb -s $selectedDevice shell input text 246810 | Out-Null
                        Invoke-TestAdb -s $selectedDevice shell input keyevent KEYCODE_ENTER | Out-Null
                        $unlockAttempts++
                    }
                }
                Start-Sleep -Milliseconds 1000
            } while ((Get-Date) -lt $awakeDeadline)
            $preparation = if ($devicePinReady) { "with test PIN 246810" } else { "without changing its lock settings" }
            throw "The Android test device could not be woken and unlocked $preparation."
        }

        Write-Host "`n== Android device UI tests ==" -ForegroundColor Green

        $deviceLockTestNames = @(
            'SafeEntrySettingsUiTest#switchingAndBackupSetupRequireProofAndNeverExposePinDuringDeviceLock',
            'SafeEntryUiTest#deviceLockCancellationReturnsActualTalkBackFocusAndAllowsRetry',
            'SafeEntryUiTest#deviceLockEnrollmentAndEveryReentryRequireAndroidAuthentication'
        )
        $deviceTestCount = 0
        $skippedDeviceLockTests = 0
        $skippedInstrumentationTests = 0
        $methodsSinceRestart = 0
        foreach ($testCase in $deviceTestCases) {
            if ($methodsSinceRestart -ge 40) {
                Restart-PhoneTestEmulator
                $methodsSinceRestart = 0
            }
            $requiresPreparedPin = $deviceLockTestNames | Where-Object { $testCase.EndsWith($_) }
            if ($requiresPreparedPin -and -not $devicePinReady) {
                Write-Warning "SKIP  $testCase (requires a disposable emulator already secured with test PIN 246810)"
                Save-DeviceTestResult -TestCase $testCase -Status "SKIPPED" -Output "Requires a disposable emulator secured with test PIN 246810."
                $skippedDeviceLockTests++
                continue
            }
            Write-Host "  RUN   $testCase" -ForegroundColor Cyan
            Set-Content -LiteralPath (Join-Path $testReportDirectory "current-test-check.txt") -Value "Android device UI test $testCase"
            $testStarted = Get-Date
            $attempt = 0
            do {
                $attempt++
                $frameworkCrash = $false
                try {
                    Invoke-TestAdb -s $selectedDevice shell am force-stop com.olive.app | Out-Null
                    Invoke-TestAdb -s $selectedDevice shell am force-stop com.olive.app.test | Out-Null
                    Ensure-DeviceAwake
                    $instrumentationOutput = Invoke-TestAdb -s $selectedDevice shell am instrument -w -r @coverageArguments -e clearPackageData true -e class $testCase com.olive.app.test/androidx.test.runner.AndroidJUnitRunner 2>&1
                    $instrumentationOutput | ForEach-Object { Write-Host $_ }
                    $deviceResult = $instrumentationOutput -join "`n"
                    $countMatch = [regex]::Match($deviceResult, 'OK \(([1-9][0-9]*) tests?\)')
                    $frameworkCrash = $deviceResult -match 'shortMsg=Process crashed|Activity client record must not be null|INSTRUMENTATION_ABORTED: System has crashed'
                    $completed = $LASTEXITCODE -eq 0 -and -not $frameworkCrash -and $deviceResult -notmatch 'FAILURES!!!'
                    $skipped = $completed -and $deviceResult -match '(?m)^INSTRUMENTATION_STATUS_CODE: -(3|4)\s*$'
                    $passed = $completed -and $countMatch.Success -and -not $skipped
                } catch {
                    $deviceResult = $_.Exception.Message
                    $completed = $false
                    $passed = $false
                    $skipped = $false
                    $countMatch = [regex]::Match('', 'OK')
                    $frameworkCrash = $deviceResult -match 'ADB timed out|could not be woken|Can.t find service|device offline|device not found'
                    if (-not $frameworkCrash) { throw }
                }
                if (-not $passed -and $attempt -eq 1 -and $frameworkCrash) {
                    Write-Warning "Android framework failed during $testCase; recovering the emulator and retrying once."
                    Restart-PhoneTestEmulator
                    $methodsSinceRestart = 0
                }
            } while (-not $passed -and $attempt -lt 2 -and $frameworkCrash)
            $methodsSinceRestart++
            $testDuration = ((Get-Date) - $testStarted).TotalSeconds
            if ($skipped) {
                $reason = [regex]::Match($deviceResult, '(?m)^INSTRUMENTATION_STATUS: stack=([^\r\n]+)').Groups[1].Value
                if (-not $reason) { $reason = "AndroidJUnitRunner marked the test as skipped." }
                Save-DeviceTestResult -TestCase $testCase -Status "SKIPPED" -Output $reason -DurationSeconds $testDuration
                $skippedInstrumentationTests++
                continue
            }
            if (-not $passed) {
                Save-DeviceTestResult -TestCase $testCase -Status "FAILED" -Output $deviceResult -DurationSeconds $testDuration
                Set-Content -LiteralPath (Join-Path $testReportDirectory "failed-test-check.txt") -Value "Android device UI test $testCase|1"
                $deviceFailures.Add($testCase)
                if ($KeepGoing) { continue }
                throw "Android device UI test $testCase failed on $selectedDevice."
            }
            if ($WithCoverage) {
                try {
                    Save-DeviceCoverage -Serial $selectedDevice -Module "app" -Name ($testCase -replace '[^A-Za-z0-9_.-]', '_')
                } catch {
                    if ($KeepGoing) {
                        Write-Warning $_.Exception.Message
                        $failedChecks.Add("Pull device coverage for app/$testCase ($($_.Exception.Message))")
                    } else {
                        throw
                    }
                }
            }
            Save-DeviceTestResult -TestCase $testCase -Status "PASSED" -Output $deviceResult -DurationSeconds $testDuration
            $deviceTestCount += [int]$countMatch.Groups[1].Value
        }
        $completedChecks.Add("Android device UI tests on $selectedDevice ($deviceTestCount passed, $skippedDeviceLockTests device-lock tests skipped, $skippedInstrumentationTests instrumentation tests skipped)")
    } catch {
        if ($KeepGoing) {
            Write-Warning $_.Exception.Message
            $failedChecks.Add("Android device UI tests ($($_.Exception.Message))")
        } else {
            throw
        }
    } finally {
        # Device-lock tests use a known PIN only on a disposable emulator. Always remove it when
        # the suite ends, including after a failed test, so the emulator is not left secured.
        if ($selectedDevice) {
            $previousErrorPreference = $ErrorActionPreference
            try {
                $ErrorActionPreference = "Continue"
                Invoke-TestAdb -s $selectedDevice shell am force-stop com.olive.app 2>&1 | Out-Null
                Invoke-TestAdb -s $selectedDevice shell am force-stop com.olive.app.test 2>&1 | Out-Null
                $clearPinResult = ((Invoke-TestAdb -s $selectedDevice shell locksettings clear --old 246810 2>&1) -join "`n").Trim()
                $clearedVerification = ((Invoke-TestAdb -s $selectedDevice shell locksettings verify --old 246810 2>&1) -join "`n").Trim()
                if ($clearedVerification -notmatch 'user has no password') {
                    Write-Warning "Could not remove the disposable emulator PIN from ${selectedDevice}: $clearPinResult $clearedVerification"
                } else {
                    Write-Host "Removed the test device lock from $selectedDevice." -ForegroundColor Cyan
                }
                Invoke-TestAdb -s $selectedDevice shell svc power stayon false 2>&1 | Out-Null
            } catch {
                $cleanupFailure = "Android device cleanup ($($_.Exception.Message))"
                Write-Warning $cleanupFailure
                $failedChecks.Add($cleanupFailure)
            } finally {
                $ErrorActionPreference = $previousErrorPreference
            }
        }
    }
}

if ($WithDeviceTests -and $WearDeviceSerial) {
    try {
        if ($WearDeviceSerial -eq $selectedDevice) { throw "Phone and watch tests require separate emulator targets." }
        $watchEmulator = ((Invoke-TestAdb -s $WearDeviceSerial shell getprop ro.kernel.qemu 2>&1) -join "`n").Trim()
        $watchFeatures = ((Invoke-TestAdb -s $WearDeviceSerial shell getprop ro.build.characteristics 2>&1) -join "`n").Trim()
        if ($watchEmulator -ne '1' -or $watchFeatures -notmatch 'watch') {
            throw "Wear UI tests require a disposable Wear OS emulator: $WearDeviceSerial"
        }
        Invoke-Checked "Build Wear UI tests" { & ".\gradlew.bat" @gradleKeepGoing "-PoliveDeviceCoverage=$WithCoverage" :wear:assembleDebug :wear:assembleDebugAndroidTest } -AlwaysThrow
        Install-AndroidTestApk -Label "Install watch app" -Adb $adb -Serial $WearDeviceSerial -Apk "$projectRoot\wear\build\outputs\apk\debug\wear-debug.apk"
        Install-AndroidTestApk -Label "Install watch UI tests" -Adb $adb -Serial $WearDeviceSerial -Apk "$projectRoot\wear\build\outputs\apk\androidTest\debug\wear-debug-androidTest.apk" -TestOnly
        Invoke-TestAdb -s $WearDeviceSerial emu power ac on | Out-Null
        Invoke-TestAdb -s $WearDeviceSerial shell svc power stayon true | Out-Null
        Invoke-TestAdb -s $WearDeviceSerial shell input keyevent KEYCODE_WAKEUP | Out-Null
        Invoke-TestAdb -s $WearDeviceSerial shell wm dismiss-keyguard | Out-Null
        $watchOutput = Invoke-TestAdb -s $WearDeviceSerial shell am instrument -w -r @coverageArguments com.olive.app.test/androidx.test.runner.AndroidJUnitRunner 2>&1
        $watchOutput | ForEach-Object { Write-Host $_ }
        $watchResult = $watchOutput -join "`n"
        $watchPassed = $LASTEXITCODE -eq 0 -and $watchResult -match 'OK \([1-9][0-9]* tests?\)' -and $watchResult -notmatch 'FAILURES!!!'
        Set-Content -LiteralPath (Join-Path $deviceReportDirectory "wear-instrumentation.log") -Value $watchResult -Encoding UTF8
        Save-DeviceTestResult -TestCase "com.olive.app.wear.WatchFitnessAccessibilityTest" -Status $(if ($watchPassed) { "PASSED" } else { "FAILED" }) -Output $watchResult
        if (-not $watchPassed) {
            $deviceFailures.Add("Wear OS UI tests")
            if (-not $KeepGoing) { throw "Wear UI tests failed on $WearDeviceSerial." }
        } else {
            if ($WithCoverage) { Save-DeviceCoverage -Serial $WearDeviceSerial -Module "wear" -Name "watch-ui" }
            $completedChecks.Add("Wear OS UI tests on $WearDeviceSerial")
        }
    } catch {
        if ($KeepGoing) {
            Write-Warning $_.Exception.Message
            $failedChecks.Add("Wear OS UI tests ($($_.Exception.Message))")
        } else {
            throw
        }
    }
} elseif ($WithDeviceTests) {
    Write-Host "Watch UI tests were not requested. Add -WearDeviceSerial <watch-emulator-serial> to include them." -ForegroundColor Yellow
}

if ($WithCoverage) {
    Set-Location -LiteralPath $projectRoot
    if ($WithDeviceTests) {
        $combinedTasks = @(':app:combinedDebugCoverageReport', ':app:deviceTestLineDetails')
        if ($WearDeviceSerial) { $combinedTasks += ':wear:combinedDebugCoverageReport' }
        Invoke-Checked "Combined unit and device coverage" { & ".\gradlew.bat" @gradleKeepGoing -PoliveLocalTest=true -PoliveDeviceCoverage=true @combinedTasks }
    }
    $androidCoverage = if ($WithDeviceTests) { "app/build/reports/coverage/combinedDebug/report.xml" } else { "app/build/reports/coverage/test/debug/report.xml" }
    $dashboardOptions = @()
    if ($WithDeviceTests) { $dashboardOptions += '--phone' }
    if ($WearDeviceSerial) { $dashboardOptions += '--watch' }
    if ($SkipFirebaseRules -and -not $DeviceTestsOnly) { $dashboardOptions += '--skip-rules' }
    Invoke-Checked "Project coverage dashboard" { & $pythonExe scripts/coverage_dashboard.py @dashboardOptions }
    $wearCoverage = if ($WearDeviceSerial) { "wear/build/reports/coverage/combinedDebug/report.xml" } else { "wear/build/reports/coverage/test/debug/report.xml" }
    $coverageChecks = @(
        @{ Name = 'Android'; Format = 'jacoco'; Path = $androidCoverage }
        @{ Name = 'Wear OS'; Format = 'jacoco'; Path = $wearCoverage }
        @{ Name = 'Web'; Format = 'lcov'; Path = 'web/coverage/combined/lcov.info' }
        @{ Name = 'Cloud Functions'; Format = 'lcov'; Path = 'functions/coverage/lcov.info' }
    )
    foreach ($check in $coverageChecks) {
        $label = "$($check.Name) line coverage (85% minimum)"
        try {
            Invoke-Checked $label { & $pythonExe scripts/check_coverage.py $check.Format $check.Path 85 --name $check.Name } -AlwaysThrow
        } catch {
            $coverageFailures.Add($label)
        }
    }
}

Set-Content -LiteralPath (Join-Path $testReportDirectory "completed-test-checks.txt") -Value $completedChecks
Remove-Item -LiteralPath (Join-Path $testReportDirectory "current-test-check.txt") -Force -ErrorAction SilentlyContinue
$allFailures = @($failedChecks.ToArray()) + @($deviceFailures.ToArray()) + @($coverageFailures.ToArray())
if ($allFailures.Count -gt 0) {
    Set-Content -LiteralPath (Join-Path $testReportDirectory "failed-test-check.txt") -Value $allFailures
    if ($completedChecks.Count -gt 0) {
        Write-Host "`nCompleted checks ($($completedChecks.Count)):" -ForegroundColor Green
        $completedChecks | ForEach-Object { Write-Host "  PASS  $_" -ForegroundColor Green }
    }
    Write-Host "`nFailed checks ($($allFailures.Count)):" -ForegroundColor Red
    $allFailures | ForEach-Object { Write-Host "  FAIL  $_" -ForegroundColor Red }
    throw "$($allFailures.Count) check(s) failed. See build/reports/failed-test-check.txt and the output above."
}
Write-Host "`nAll requested Olive tests passed ($($completedChecks.Count) checks):" -ForegroundColor Green
$completedChecks | ForEach-Object { Write-Host "  PASS  $_" -ForegroundColor Green }
} finally {
    if ($ownsTestRunMutex) { [void]$testRunMutex.ReleaseMutex() }
    $testRunMutex.Dispose()
}
