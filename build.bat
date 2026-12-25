@echo off
cd /d "%~dp0"
if exist gradlew.bat (
    call gradlew.bat build
) else (
    call gradle build
)
if errorlevel 1 (echo BUILD FAILED) else (echo File jar nam trong build\libs)
pause
