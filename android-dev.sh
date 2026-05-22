#!/bin/bash

echo "========================================"
echo "Starting Android Emulator & Installing App"
echo "========================================"

# Set Android SDK path
ANDROID_SDK="C:/Users/PC/AppData/Local/Android/Sdk"

rebuild_and_install() {
    echo ""
    echo "[$(date '+%H:%M:%S')] File changed - rebuilding app..."
    
    
    if [ $? -eq 0 ]; then
        echo "[$(date '+%H:%M:%S')] Build successful - relaunching app..."
        sleep 2
        "$ANDROID_SDK/platform-tools/adb.exe" shell am start -n com.example.chatapp/.ui.activities.SplashActivity
        echo "[$(date '+%H:%M:%S')] App restarted!"
    else
        echo "[$(date '+%H:%M:%S')] Build failed!"
    fi
}

# Check if emulator already running
echo ""
echo "[1/5] Checking if emulator is running..."
if pgrep -f "emulator.*ChatApp_Emulator" > /dev/null; then
    echo "Emulator already running!"
else
    echo "[2/5] Starting emulator..."
    "$ANDROID_SDK/emulator/emulator.exe" -avd ChatApp_Emulator -no-boot-anim &
    EMULATOR_PID=$!
    echo "Emulator PID: $EMULATOR_PID"
    echo "Waiting for emulator to start (60 seconds)..."
    sleep 60
fi

# Wait for device to be ready
echo ""
echo "[3/5] Waiting for device to be ONLINE..."
"$ANDROID_SDK/platform-tools/adb.exe" kill-server
sleep 2
"$ANDROID_SDK/platform-tools/adb.exe" start-server
sleep 3

for i in {1..60}; do
    DEVICE_LINE=$("$ANDROID_SDK/platform-tools/adb.exe" devices | grep -E "emulator-.*\sdevice$" || true)
    if [ -n "$DEVICE_LINE" ]; then
        echo "Device is ONLINE: $DEVICE_LINE"
        break
    fi
    echo "Attempt $i/60: no online emulator yet. Waiting..."
    sleep 2
done

# if still not online, show full adb devices list
DEVICE_LINE=$("$ANDROID_SDK/platform-tools/adb.exe" devices)
if ! echo "$DEVICE_LINE" | grep -E "emulator-.*\sdevice$" > /dev/null; then
    echo ""
    echo "[ERROR] No emulator reached ONLINE state yet. Current adb devices:"
    echo "$DEVICE_LINE"
    echo "Please wait until emulator boots fully and try again."
    exit 1
fi

# List all devices
echo ""
echo "[4/5] Current devices:"
"$ANDROID_SDK/platform-tools/adb.exe" devices

# Build and install app
echo ""
echo "[5/5] Building and installing app..."
./gradlew installDebug

if [ $? -eq 0 ]; then

# Track last modification time
LAST_MOD=0

# Watch for file changes every 2 seconds
while true; do
    sleep 2
    
    # Check Java files
    for file in $(find app/src/main/java -name "*.java" -type f 2>/dev/null); do
        MOD=$(stat -f%m "$file" 2>/dev/null || stat -c%Y "$file" 2>/dev/null || echo 0)
        if [ "$MOD" -gt "$LAST_MOD" ]; then
            LAST_MOD=$MOD
            rebuild_and_install
            break
        fi
    done
    
    # Check resource files
    for file in $(find app/src/main/res -type f 2>/dev/null); do
        MOD=$(stat -f%m "$file" 2>/dev/null || stat -c%Y "$file" 2>/dev/null || echo 0)
        if [ "$MOD" -gt "$LAST_MOD" ]; then
            LAST_MOD=$MOD
            rebuild_and_install
            break
        fi
    done
done


    echo ""
    echo "========================================"
    echo "App installed successfully!"
    echo "========================================"
    
    # Launch the app
    echo ""
    echo "Launching app on emulator..."
    sleep 3
    "$ANDROID_SDK/platform-tools/adb.exe" shell am start -n com.example.chatapp/.ui.activities.SplashActivity
    
    echo ""
    echo "========================================"
    echo "SUCCESS! App is running on emulator"
    echo "========================================"
else
    echo ""
    echo "ERROR! Build or install failed"
fi

