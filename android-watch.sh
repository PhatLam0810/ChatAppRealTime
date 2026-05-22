#!/bin/bash

echo "========================================"
echo "Android Dev Watch Mode"
echo "Auto rebuild on file changes"
echo "========================================"

# Set Android SDK path
ANDROID_SDK="C:/Users/PC/AppData/Local/Android/Sdk"

# Function to rebuild and reinstall
rebuild_and_install() {
    echo ""
    echo "[$(date '+%H:%M:%S')] File changed - rebuilding app..."
    
    ./gradlew installDebug
    
    if [ $? -eq 0 ]; then
        echo "[$(date '+%H:%M:%S')] Build successful - relaunching app..."
        sleep 2
        "$ANDROID_SDK/platform-tools/adb.exe" shell am start -n com.example.chatapp/.ui.activities.SplashActivity
        echo "[$(date '+%H:%M:%S')] App restarted!"
    else
        echo "[$(date '+%H:%M:%S')] Build failed!"
    fi
}

# Check if device is online
echo ""
echo "Checking device connection..."
"$ANDROID_SDK/platform-tools/adb.exe" devices | grep -q device
if [ $? -ne 0 ]; then
    echo "ERROR: No device found. Start emulator first with: yarn android:dev"
    exit 1
fi

echo "Device connected! Watching for file changes..."
echo "Press Ctrl+C to stop watching"
echo ""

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

