#!/usr/bin/env sh
# ============================================================
#  Encerra a API Spring (processo Java escutando na porta).
#  Porta vem da variavel PORT (padrao 8080), a mesma que o app le.
#  Uso: ./stop.sh   (ou PORT=9000 ./stop.sh)
#  (No Windows, use stop.bat.)
# ============================================================

PORTA="${PORT:-8080}"

if ! command -v lsof >/dev/null 2>&1; then
    echo "Este script usa 'lsof' (disponivel no Linux/macOS/WSL)."
    echo "No Windows, use stop.bat."
    exit 1
fi

PID=$(lsof -ti tcp:"$PORTA" 2>/dev/null)

if [ -z "$PID" ]; then
    echo "Nenhum processo na porta $PORTA (API ja parada)."
    exit 0
fi

echo "Encerrando o processo $PID (porta $PORTA)..."
kill "$PID" 2>/dev/null || kill -9 "$PID" 2>/dev/null
echo "API Spring encerrada com sucesso."
