@echo off
setlocal
cd /d "%~dp0"
title MFG Tracker

where java >nul 2>nul
if errorlevel 1 (
    echo [ERROR] Java not found. Please install JDK 17+: https://adoptium.net/
    pause
    exit /b 1
)
echo === Java version ===
java -version

set "MVN=mvn"
where mvn >nul 2>nul
if not errorlevel 1 goto run

set "MVN_VER=3.9.11"
set "MVN_HOME=%USERPROFILE%\.m2\portable-maven\apache-maven-%MVN_VER%"
if exist "%MVN_HOME%\bin\mvn.cmd" goto havemaven

echo === Maven not found - downloading portable Maven %MVN_VER% (one time) ===
powershell -NoProfile -ExecutionPolicy Bypass -Command ^
  "$ErrorActionPreference='Stop';" ^
  "$dir=Join-Path $env:USERPROFILE '.m2\portable-maven';" ^
  "New-Item -ItemType Directory -Force -Path $dir | Out-Null;" ^
  "$zip=Join-Path $dir 'maven.zip';" ^
  "Invoke-WebRequest -Uri 'https://archive.apache.org/dist/maven/maven-3/%MVN_VER%/binaries/apache-maven-%MVN_VER%-bin.zip' -OutFile $zip;" ^
  "Expand-Archive -Path $zip -DestinationPath $dir -Force;" ^
  "Remove-Item $zip"
if errorlevel 1 (
    echo [ERROR] Could not download Maven. Check your internet connection.
    pause
    exit /b 1
)

:havemaven
set "MVN=%MVN_HOME%\bin\mvn.cmd"

:run
echo.
echo === Starting app... first run downloads dependencies (a few minutes) ===
echo === When you see "Started MfgTrackerApplication", open http://localhost:8080 ===
echo.
call "%MVN%" spring-boot:run
echo.
echo App stopped.
pause
