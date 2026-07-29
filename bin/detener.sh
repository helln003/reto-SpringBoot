#!/usr/bin/env bash
#
# detener.sh - Detiene el servicio de facturación iniciado con iniciar.sh.
#
set -euo pipefail

DIRECTORIO_BASE="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
LOG="$DIRECTORIO_BASE/bin/facturacion.log"
PID_FILE="$DIRECTORIO_BASE/bin/facturacion.pid"

if [ ! -f "$PID_FILE" ]; then
    echo "No se encontró $PID_FILE. ¿El servicio está en ejecución?"
    exit 1
fi

PID="$(cat "$PID_FILE")"
echo "Deteniendo el servicio de facturación (PID $PID)..."
kill "$PID" 2>/dev/null || true

for i in 1 2 3 4 5; do
    if ! kill -0 "$PID" 2>/dev/null; then
        break
    fi
    sleep 1
done

if kill -0 "$PID" 2>/dev/null; then
    echo "El proceso no respondió; forzando la detención..."
    kill -9 "$PID" 2>/dev/null || true
fi

echo "$(date '+%Y-%m-%d %H:%M:%S') - Servicio detenido manualmente." >> "$LOG"
rm -f "$PID_FILE"
echo "Servicio detenido correctamente."
