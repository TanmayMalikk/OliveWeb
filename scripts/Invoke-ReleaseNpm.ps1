param(
    [Parameter(ValueFromRemainingArguments = $true)]
    [string[]]$NpmArguments
)
$ErrorActionPreference = 'Stop'

# Match functions/package.json without replacing the developer's global Node installation.
$npmCommand = Get-Command npm.cmd -ErrorAction Stop
$npmCli = Join-Path (Split-Path -Parent $npmCommand.Source) 'node_modules/npm/bin/npm-cli.js'
if (-not (Test-Path -LiteralPath $npmCli -PathType Leaf)) {
    throw 'Could not locate npm-cli.js beside npm.cmd. Install Node.js 22 and npm.'
}
$nodeVersion = & node --version
if ($LASTEXITCODE -ne 0) { throw 'Could not determine the Node.js version.' }
$versionMatch = [regex]::Match(($nodeVersion -join '').Trim(), '^v(?<major>\d+)\.\d+\.\d+')
if (-not $versionMatch.Success) { throw 'Could not parse the Node.js version.' }
$major = $versionMatch.Groups['major'].Value
if ($major -eq '22') {
    & node $npmCli @NpmArguments
} else {
    # npm exec caches the official Node 22 package; npm itself also runs under Node 22.
    & npx.cmd --yes --package=node@22 -- node $npmCli @NpmArguments
}
if ($LASTEXITCODE -ne 0) { throw "Release npm command failed (exit $LASTEXITCODE)." }
