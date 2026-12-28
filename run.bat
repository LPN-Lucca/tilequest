@echo off
rem Lance TileQuest sous Windows : run.bat

rem On se place dans le dossier du projet
cd /d "%~dp0"

rem Comme Gradle : le Java de JAVA_HOME passe avant celui du PATH
if defined JAVA_HOME set "PATH=%JAVA_HOME%\bin;%PATH%"

java -version >nul 2>nul
if errorlevel 1 (
    echo Java est introuvable. Installe Java 17 : https://adoptium.net
    pause
    exit /b 1
)

rem Lit le numero de version de Java, par exemple 17
set "VERSION=0"
for /f "tokens=3" %%v in ('java -version 2^>^&1 ^| findstr /c:" version "') do set "VERSION=%%~v"
for /f "delims=.-" %%v in ("%VERSION%") do set "VERSION=%%v"
if %VERSION% LSS 17 (
    echo Ton Java est trop ancien. Installe Java 17 : https://adoptium.net
    pause
    exit /b 1
)

call gradlew.bat lwjgl3:run
if errorlevel 1 pause
