@echo off
title Revertir Wire Core al modo Multi-Custodio + Docentes
cd /d "%~dp0\.."

echo ============================================================================
echo  Restaurando Wire Core al modo Multi-Custodio (Ing. Dorian, Ph.D. Wilson,
echo  Lic. Victor, Auditoria) y soporte de Docentes Responsables...
echo ============================================================================
echo.

xcopy /E /Y /I "%~dp0sql" "sql\" >nul
xcopy /E /Y /I "%~dp0src" "src\" >nul
copy /Y "%~dp0README.md" "README.md" >nul

echo [1/3] Archivos sql/, src/ y README.md restaurados.
echo [2/3] Reinstalando base de datos lab_unah_choluteca en MySQL 8.0...
powershell -NoProfile -ExecutionPolicy Bypass -Command ^
  "$props = Get-Content 'db.properties' | Where-Object { $_ -match '=' } | ConvertFrom-StringData; " ^
  "$env:MYSQL_PWD = $props['db.password']; " ^
  "$mysql = 'C:\Program Files\MySQL\MySQL Server 8.0\bin\mysql.exe'; " ^
  "Get-Content 'sql\00_instalar_todo.sql' -Raw -Encoding UTF8 | & $mysql -h $props['db.host'] -P $props['db.port'] -u $props['db.user'] --default-character-set=utf8mb4"

if errorlevel 1 (
    echo [AVISO] No se pudo reinstalar MySQL automaticamente; ejecute sql\00_instalar_todo.sql en Workbench.
)

echo [3/3] Recompilando proyecto JavaFX con Maven...
set "JAVA_HOME=C:\Program Files\Java\jdk-26"
call "C:\Program Files\Apache NetBeans\java\maven\bin\mvn.cmd" -o clean compile

echo.
echo Listo. Wire Core quedo restaurado a su configuracion Multi-Custodio original.
pause
