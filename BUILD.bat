@echo off
setlocal
cd /d "%~dp0"
if not exist tools mkdir tools

echo Building Errenx Client. The first run downloads Java and Gradle
echo and can take 5 to 15 minutes. Keep this window open.
echo.

if exist "tools\gradle-9.2.1\bin\gradle.bat" goto java
echo [1/3] Downloading Gradle...
curl.exe -L --fail -o tools\gradle.zip https://services.gradle.org/distributions/gradle-9.2.1-bin.zip
if errorlevel 1 goto nodownload
tar -xf tools\gradle.zip -C tools
if errorlevel 1 goto nodownload

:java
for /d %%D in ("tools\jdk-21*") do set "JAVA_HOME=%%~fD"
if defined JAVA_HOME if exist "%JAVA_HOME%\bin\javac.exe" goto build
echo [2/3] Downloading Java 21...
curl.exe -L --fail -o tools\jdk.zip https://api.adoptium.net/v3/binary/latest/21/ga/windows/x64/jdk/hotspot/normal/eclipse
if errorlevel 1 goto nodownload
tar -xf tools\jdk.zip -C tools
if errorlevel 1 goto nodownload
for /d %%D in ("tools\jdk-21*") do set "JAVA_HOME=%%~fD"

:build
echo [3/3] Building the mod...
call "tools\gradle-9.2.1\bin\gradle.bat" build --no-daemon > build-log.txt 2>&1
if errorlevel 1 goto failed
echo.
echo DONE. Drag errenx-client-1.0.0.jar from the window that opens into your mods folder.
explorer "%~dp0build\libs"
goto end

:nodownload
echo.
echo A download failed. Check your internet connection and run BUILD.bat again.
goto end

:failed
echo.
echo The build failed. Send the file build-log.txt to Claude.
explorer /select,"%~dp0build-log.txt"

:end
pause
