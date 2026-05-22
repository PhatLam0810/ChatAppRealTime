@echo off
setlocal enabledelayedexpansion

echo ========================================
echo Starting Android Emulator ^& Installing App
echo ========================================

REM Set Android SDK path
set ANDROID_SDK=C:\Users\PC\AppData\Local\Android\Sdk

REM Check if emulator already running
echo.
echo [1/4] Checking if emulator is running...
tasklist | find /i "emulator" >nul 2>&1
if %errorlevel% equ 0 (
    echo Emulator already running!
) else (
    echo [2/4] Starting emulator...
    start "" "%ANDROID_SDK%\emulator\emulator.exe" -avd ChatApp_Emulator -no-boot-anim
    echo Waiting for emulator to start (45 seconds)...
    timeout /t 45 /nobreak
)

REM Check adb connection
echo.
echo [3/4] Waiting for device connection...
"%ANDROID_SDK%\platform-tools\adb.exe" wait-for-device
echo Device connected!

REM Build and install app
echo.
echo [4/4] Building and installing app...
call .\gradlew.bat installDebug

if %errorlevel% equ 0 (
    echo.
    echo ========================================
    echo SUCCESS! App installed on emulator
    echo ========================================
) else (
    echo.
    echo ERROR! Build or install failed
)

endlocal
