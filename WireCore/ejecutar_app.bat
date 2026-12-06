@echo off
cd /d "%~dp0"
if exist "C:\Program Files\Java\jdk-26" (
    set "JAVA_HOME=C:\Program Files\Java\jdk-26"
) else (
    set "JAVA_HOME=C:\Program Files\Apache NetBeans\jdk"
)
call "C:\Program Files\Apache NetBeans\java\maven\bin\mvn.cmd" -o javafx:run
if errorlevel 1 pause
