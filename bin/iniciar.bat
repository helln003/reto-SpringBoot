@echo off
REM iniciar.bat - Inicia el servicio de facturacion como aplicacion Spring Boot (Windows).
setlocal
set "DIRECTORIO_BASE=%~dp0.."
set "JAR=%DIRECTORIO_BASE%\target\facturacion-0.0.1-SNAPSHOT.jar"
set "LOG=%DIRECTORIO_BASE%\bin\facturacion.log"

if not exist "%JAR%" (
    echo ERROR: no se encontro el jar en %JAR%
    echo Genera el jar primero con:  mvnw.cmd clean package
    exit /b 1
)

echo Iniciando el servicio de facturacion...
start "facturacion" /b cmd /c "java -jar ""%JAR%"" > ""%LOG%"" 2>&1"
echo Servicio iniciado. Bitacora (log): %LOG%
endlocal
