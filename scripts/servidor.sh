#!/usr/bin/env bash
# Arranca el servidor RMI en claro (JRMP). Uso: ./servidor.sh [IP_ANUNCIADA]
set -euo pipefail
HERE="$(cd "$(dirname "$0")/.." && pwd)"
IP="${1:-192.168.56.101}"
cd "$HERE/src"
exec java -Djava.rmi.server.hostname="$IP" mx.ipn.esimecu.rpc.ServidorRMI
