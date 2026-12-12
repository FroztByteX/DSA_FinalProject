@echo off
cd /d "%~dp0"

where javac >nul 2>nul
if errorlevel 1 (
    if defined JAVA_HOME (
        set "PATH=%JAVA_HOME%\bin;%PATH%"
    )
)
where javac >nul 2>nul
if errorlevel 1 (
    echo javac was not found. Install a JDK ^(for example Temurin 21 or newer^) and try again.
    pause
    exit /b 1
)

if exist out rmdir /s /q out
mkdir out
dir /s /b src\*.java > sources.txt
javac -encoding UTF-8 -d out @sources.txt
if errorlevel 1 (
    echo.
    echo Compile failed. Copy the errors above and send them to me.
    pause
    exit /b 1
)

java -cp out circa.Main
