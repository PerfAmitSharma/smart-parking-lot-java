@echo off
REM Setup Gradle Wrapper for Smart Parking Lot Project

echo Setting up Gradle Wrapper...

REM Download Gradle distribution
set GRADLE_VERSION=8.5
set GRADLE_URL=https://services.gradle.org/distributions/gradle-%GRADLE_VERSION%-bin.zip
set WRAPPER_JAR=%~dp0gradle\wrapper\gradle-wrapper.jar
set GRADLE_ZIP=%~dp0gradle\wrapper\gradle-%GRADLE_VERSION%-bin.zip

if not exist "%WRAPPER_JAR%" (
    echo Downloading Gradle %GRADLE_VERSION%...
    powershell -NoProfile -ExecutionPolicy Bypass -Command "Invoke-WebRequest -Uri '%GRADLE_URL%' -OutFile '%GRADLE_ZIP%' -ErrorAction Stop; Expand-Archive -Path '%GRADLE_ZIP%' -DestinationPath '%~dp0gradle\wrapper' -ErrorAction Stop; Remove-Item '%GRADLE_ZIP%' -ErrorAction Stop" 2>nul
    
    if errorlevel 1 (
        echo Error downloading Gradle. Please download from: %GRADLE_URL%
        echo And extract to: %~dp0gradle\wrapper
        exit /b 1
    )
    echo Gradle setup completed!
) else (
    echo Gradle wrapper already installed.
)

echo.
echo You can now build with:
echo   .\gradlew.bat build
echo.
