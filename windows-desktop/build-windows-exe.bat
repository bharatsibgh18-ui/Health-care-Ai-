@echo off
cd /d "%~dp0"
echo Installing Windows desktop build dependencies...
call npm install
if errorlevel 1 exit /b 1
echo Building standalone Windows executable (Health_Care_AI_v24.exe)...
call npm run dist:win
if errorlevel 1 exit /b 1
if not exist "..\app" mkdir "..\app"
copy /Y "dist\Health_Care_AI_v24.exe" "..\app\Health_Care_AI_v24.exe" >nul
if errorlevel 1 exit /b 1
echo Build complete! Executable copied to ..\app\Health_Care_AI_v24.exe
