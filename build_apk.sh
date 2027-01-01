#!/bin/bash
# Build script for Olyalya APK (Linux/Mac)

set -e

echo "Building Olyalya APK..."
echo

# Check for local.properties
if [ ! -f "local.properties" ]; then
    echo "WARNING: local.properties not found!"
    echo "Creating from template..."
    cp local.properties.template local.properties
    echo
    echo "Please edit local.properties and add your OpenWeatherMap API key:"
    echo "OPENWEATHER_API_KEY=your_key_here"
    echo
    read -p "Press Enter to continue after editing..."
fi

# Build debug APK
echo "Building debug APK..."
./gradlew assembleDebug

echo
echo "BUILD SUCCESSFUL!"
echo "APK location: app/build/outputs/apk/debug/app-debug.apk"
echo

# Try to install if device connected
if adb devices | grep -q "device$"; then
    echo "Installing on connected device..."
    adb install -r app/build/outputs/apk/debug/app-debug.apk
    if [ $? -eq 0 ]; then
        echo "Installed successfully!"
    else
        echo "Install failed (maybe app not uninstalled first)"
    fi
else
    echo "No device connected. Skipping install."
fi