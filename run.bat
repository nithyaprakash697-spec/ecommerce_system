@echo off
REM Compiles the project and starts the E-commerce System.
REM Usage: run.bat          (run the program)
REM        run.bat test     (run the automated tests)
chcp 65001 > nul
cd /d "%~dp0"
if not exist out mkdir out
dir /s /b src\*.java tests\*.java > sources.txt
javac -encoding UTF-8 -d out @sources.txt
if errorlevel 1 exit /b 1
if "%1"=="test" (
    java -Dfile.encoding=UTF-8 -cp out com.ecommerce.TestRunner
) else (
    java -Dfile.encoding=UTF-8 -cp out com.ecommerce.Main
)
