@echo off
REM detener.bat - Detiene el servicio de facturacion (Windows).
setlocal
echo Deteniendo el servicio de facturacion...
for /f "tokens=5" %%p in ('netstat -ano ^| findstr :8080 ^| findstr LISTENING') do (
    echo Terminando proceso con PID %%p
    taskkill /F /PID %%p >nul 2>&1
)
echo Servicio detenido.
endlocal
