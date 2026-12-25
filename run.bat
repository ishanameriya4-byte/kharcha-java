@echo off
title Kharcha
cd /d "%~dp0"
set "MVN=mvn"
where mvn >nul 2>nul
if errorlevel 1 set "MVN=C:\Program Files\NetBeans-16\netbeans\java\maven\bin\mvn.cmd"
if not defined JAVA_HOME for /d %%j in ("C:\Program Files\Java\jdk*") do set "JAVA_HOME=%%j"
if not defined JAVA_HOME (
  echo No JDK was found. Install JDK 17 or newer, or open this folder in NetBeans and press Run.
  pause
  exit /b 1
)
echo Starting Kharcha. Keep this window open while you use it.
start "" /b cmd /c "timeout /t 12 /nobreak >nul & start http://localhost:8081"
call "%MVN%" -q compile exec:java
pause
