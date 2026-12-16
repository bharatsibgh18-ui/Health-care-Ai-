$ErrorActionPreference = "Stop"
Set-Location $PSScriptRoot

Write-Host "Installing Windows desktop build dependencies..."
npm install

Write-Host "Building standalone Windows NSIS installer (.exe)..."
npm run dist:win

$distExe = Join-Path $PSScriptRoot "dist\Health_Care_AI.exe"
$appExe  = Join-Path $PSScriptRoot "..\app\Health_Care_AI.exe"

if (Test-Path $distExe) {
    Copy-Item -Path $distExe -Destination $appExe -Force
    Write-Host "Build complete! Installer placed at $appExe"
} else {
    throw "Expected installer was not found at $distExe"
}
