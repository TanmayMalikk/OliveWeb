# Launches the Olive presentation (bridge + browser).
Set-Location -Path $PSScriptRoot
if (-not (Test-Path (Join-Path $PSScriptRoot 'node_modules'))) { npm install }
npm run presentation
