#!/usr/bin/env bash
#
# iniciar.sh - Inicia el servicio de facturación como aplicación Spring Boot.
# Ejecuta el .jar generado por Maven y redirige la salida de consola a un archivo log.
#
set -euo pipefail

DIRECTORIO_BASE="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
JAR="$DIRECTORIO_BASE/target/facturacion-0.0.1-SNAPSHOT.jar"
LOG="$DIRECTORIO_BASE/bin/facturacion.log"
PID_FILE="$DIRECTORIO_BASE/bin/facturacion.pid"

if [ ! -f "$JAR" ]; then
    echo "ERROR: no se encontró el jar en $JAR"
    echo "Genera el jar primero con:  ./mvnw clean package"
    exit 1
fi

if [ -f "$PID_FILE" ] && kill -0 "$(cat "$PID_FILE")" 2>/dev/null; then
    echo "El servicio ya está en ejecución (PID $(cat "$PID_FILE"))."
    exit 1
fi

echo "Iniciando el servicio de facturación..."
nohup java -jar "$JAR" > "$LOG" 2>&1 &
echo $! > "$PID_FILE"
echo "Servicio iniciado con PID $(cat "$PID_FILE")."
echo "Bitácora (log): $LOG"
