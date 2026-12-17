# Health Care AI — Windows Desktop `.exe` Build Guide

This folder configures the complete standalone **Windows Desktop (`x64`)** suite of **Health Care AI v24.0** (AI Triage & Report Photo Analyzer, Vitals Tracker, Symptom Logger, Hydration & Medicines, BMI/Lab Reference, Emergency SOS & First Aid, Profile/PM-JAY/ABHA & Clinical Export).

## Output Location
The standalone directly runnable Windows executable is placed inside the repository's `app/` folder:
`app/Health_Care_AI_v24.exe`

## Build Requirements
- Node.js 20+ (with `npm`)
- Windows 10 / 11 (`x64`) or Linux

## Exact Build Command
Run from the project root:
```powershell
cd windows-desktop
npm install
npm run dist:win
Copy-Item dist\Health_Care_AI_v24.exe ..\app\Health_Care_AI_v24.exe -Force
```
Or simply run `windows-desktop\build-windows-exe.bat` (or `.\windows-desktop\build-windows-exe.ps1`).
