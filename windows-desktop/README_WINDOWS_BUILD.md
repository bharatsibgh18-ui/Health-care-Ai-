# Health Care AI — Windows Desktop `.exe` Build Guide

This folder configures the standalone **Windows Desktop (`x64`)** edition of **Health Care AI** using **Electron** and **electron-builder (NSIS)**.

## Output Location
The standalone directly runnable Windows executable is placed inside the repository's `app/` folder:
`app/Health_Care_AI.exe`

## Build Requirements
- Node.js 20+ (with `npm`)
- Windows 10 / 11 (`x64`) or Linux (for standalone `Health_Care_AI.exe`)

## Exact Build Command
Run from the project root:
```powershell
cd windows-desktop
npm install
npm run dist:win
Copy-Item dist\Health_Care_AI.exe ..\app\Health_Care_AI.exe -Force
```
If running on a Windows machine and you specifically want a classic Start-Menu NSIS installer, run `npm run dist:win:nsis`.
Or simply run `windows-desktop\build-windows-exe.bat` (or `.\windows-desktop\build-windows-exe.ps1`).
