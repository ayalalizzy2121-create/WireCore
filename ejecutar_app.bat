@echo off
cd /d "%~dp0"
if exist "C:\Program Files\Java\jdk-26" (
    set "JAVA_HOME=C:\Program Files\Java\jdk-26"
) else if exist "C:\Program Files\Apache NetBeans\jdk" (
    set "JAVA_HOME=C:\Program Files\Apache NetBeans\jdk"
)

if exist "C:\Program Files\Apache NetBeans\java\maven\bin\mvn.cmd" (
    call "C:\Program Files\Apache NetBeans\java\maven\bin\mvn.cmd" javafx:run
) else (
    call mvn javafx:run
)
if errorlevel 1 pause
