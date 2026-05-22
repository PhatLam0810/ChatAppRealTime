@echo off
setlocal enabledelayedexpansion

echo ========================================
echo Android Dev Watch Mode
echo Auto rebuild on file changes
echo ========================================

REM Set Android SDK path
set ANDROID_SDK=C:\Users\PC\AppData\Local\Android\Sdk

REM Check if device is online
echo.
echo Checking device connection...
"%ANDROID_SDK%\platform-tools\adb.exe" devices | find /i "device" >nul
if %errorlevel% neq 0 (
    echo ERROR: No device found. Start emulator first with: yarn android:dev
    exit /b 1
)

echo Device connected! Watching for file changes...
echo Press Ctrl+C to stop watching
echo.

REM Use PowerShell FileSystemWatcher
powershell -NoProfile -ExecutionPolicy Bypass -Command ^
"^
$watcher = New-Object System.IO.FileSystemWatcher; ^
$watcher.Path = (Get-Location).Path + '\app\src'; ^
$watcher.IncludeSubdirectories = $true; ^
$watcher.EnableRaisingEvents = $true; ^
$lastChange = Get-Date; ^
^
$action = { ^
    $current = Get-Date; ^
    if (($current - $lastChange).TotalSeconds -gt 2) { ^
        $lastChange = $current; ^
        Write-Host \"[$(Get-Date -Format 'HH:mm:ss')] File changed - rebuilding app...\"; ^
        Set-Location (Get-Location); ^
        & .\gradlew.bat installDebug 2>&1 | Out-Host; ^
        if ($LASTEXITCODE -eq 0) { ^
            Write-Host \"[$(Get-Date -Format 'HH:mm:ss')] Build successful - relaunching app...\"; ^
            Start-Sleep -Seconds 2; ^
            & \"$env:ANDROID_SDK\platform-tools\adb.exe\" shell am start -n com.example.chatapp/.ui.activities.SplashActivity 2>&1 | Out-Host; ^
            Write-Host \"[$(Get-Date -Format 'HH:mm:ss')] App restarted!\"; ^
        } else { ^
            Write-Host \"[$(Get-Date -Format 'HH:mm:ss')] Build failed!\"; ^
        } ^
    } ^
}; ^
^
Register-ObjectEvent -InputObject $watcher -EventName 'Changed' -Action $action -SourceIdentifier FileChanged | Out-Null; ^
Write-Host 'File watcher active. Press Ctrl+C to stop.'; ^
while ($true) { Start-Sleep -Seconds 1 } ^
"

endlocal
