$ErrorActionPreference = "Stop"
Set-Location $PSScriptRoot

Write-Host "Installing Windows desktop build dependencies..."
npm install

Write-Host "Building standalone Windows executable (Health_Care_AI_v24.exe)..."
npm run dist:win

$distExe = Join-Path $PSScriptRoot "dist\Health_Care_AI_v24.exe"
$appExe  = Join-Path $PSScriptRoot "..\app\Health_Care_AI_v24.exe"

if (Test-Path $distExe) {
    Copy-Item -Path $distExe -Destination $appExe -Force
    Write-Host "Build complete! Executable placed at $appExe"
} else {
    throw "Expected executable was not found at $distExe"
}
