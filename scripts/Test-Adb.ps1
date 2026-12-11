# Run test-device commands with bounded waits, including setup and cleanup commands.
function Invoke-TestAdb {
    $commandArguments = @($args | ForEach-Object { [string]$_ })
    $timeoutSeconds = 30
    if ($commandArguments -contains 'wait-for-device') { $timeoutSeconds = 60 }
    if ($commandArguments -contains 'install') { $timeoutSeconds = 120 }
    if ($commandArguments -contains 'instrument') {
        # Phone methods run separately; the complete watch suite runs in one process.
        $timeoutSeconds = if ($commandArguments -contains 'class') { 300 } else { 600 }
    }
    $quotedArguments = foreach ($argument in $commandArguments) {
        # ProcessStartInfo.Arguments uses Windows command-line quoting on PowerShell 5.
        if ($argument -match '[\s"]' -or $argument.Length -eq 0) {
            '"' + ([regex]::Replace(([regex]::Replace($argument, '(\\*)"', '$1$1\"')), '(\\+)$', '$1$1')) + '"'
        } else { $argument }
    }
    $process = [System.Diagnostics.Process]::new()
    $process.StartInfo.FileName = $adb
    $process.StartInfo.Arguments = $quotedArguments -join ' '
    $process.StartInfo.UseShellExecute = $false
    $process.StartInfo.CreateNoWindow = $true
    $process.StartInfo.RedirectStandardOutput = $true
    $process.StartInfo.RedirectStandardError = $true
    $started = $false
    try {
        [void]$process.Start()
        $started = $true
        $stdout = $process.StandardOutput.ReadToEndAsync()
        $stderr = $process.StandardError.ReadToEndAsync()
        if (-not $process.WaitForExit($timeoutSeconds * 1000)) {
            $global:LASTEXITCODE = 124
            throw "ADB timed out after $timeoutSeconds seconds: $($commandArguments -join ' '). Restart the test emulator before resuming."
        }
        if (-not $stdout.Wait(5000) -or -not $stderr.Wait(5000)) {
            $global:LASTEXITCODE = 124
            throw "ADB output did not close: $($commandArguments -join ' ')."
        }
        $global:LASTEXITCODE = $process.ExitCode
        foreach ($output in @($stdout.Result, $stderr.Result)) {
            if ($output) { $output -split '\r?\n' | Where-Object { $_ -ne '' } }
        }
    } finally {
        if ($started -and -not $process.HasExited) { $process.Kill(); [void]$process.WaitForExit(5000) }
        $process.Dispose()
    }
}
