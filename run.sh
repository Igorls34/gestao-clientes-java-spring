#!/usr/bin/env sh
# ============================================================
#  Script UNICO para rodar os projetos do estudo.
#
#  Uso:
#    ./run.sh core [sqlite|memoria]   -> CLI do Java puro
#    ./run.sh spring                  -> API Spring (Fase 3)
# ============================================================

ROOT="$(cd "$(dirname "$0")" && pwd)"

case "${1:-}" in
    core)
        PERSISTENCIA="${2:-sqlite}"
        cd "$ROOT/cliente-core-java" || exit 1
        mvn -q compile exec:java -Dexec.args="$PERSISTENCIA"
        ;;
    spring)
        if [ ! -d "$ROOT/cliente-api-spring" ]; then
            echo
            echo "O projeto Spring ainda nao foi criado (sera feito na Fase 3)."
            echo
            exit 1
        fi
        cd "$ROOT/cliente-api-spring" || exit 1
        mvn spring-boot:run
        ;;
    *)
        echo
        echo "Uso:"
        echo "  ./run.sh core [sqlite|memoria]   (CLI do Java puro)"
        echo "  ./run.sh spring                  (API Spring - Fase 3)"
        echo
        exit 1
        ;;
esac
