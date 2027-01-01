@echo off
chcp 65001 >nul
echo Building Olyalya APK...
echo.

REM Check for local.properties
if not exist "local.properties" (
    echo WARNING: local.properties not found!
    echo Creating from template...
    copy local.properties.template local.properties >nul
    echo.
    echo Please edit local.properties and add your OpenWeatherMap API key:
    echo OPENWEATHER_API_KEY=your_key_here
    echo.
    pause
)

REM Build debug APK
echo Building debug APK...
gradlew.bat assembleDebug

if %errorlevel% neq 0 (
    echo.
    echo BUILD FAILED!
    pause
    exit /b 1
)

echo.
echo BUILD SUCCESSFUL!
echo APK location: app\build\outputs\apk\debug\app-debug.apk
echo.

REM Try to install if device connected
adb devices | findstr /R "device$" >nul
if %errorlevel% equ 0 (
    echo Installing on connected device...
    adb install -r app\build\outputs\apk\debug\app-debug.apk
    if %errorlevel% equ 0 (
        echo Installed successfully!
    ) else (
        echo Install failed (maybe app not uninstalled first)
    )
) else (
    echo No device connected. Skipping install.
)

pause