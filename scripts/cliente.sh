#!/usr/bin/env bash
# Ejecuta el cliente RMI en claro. Uso: ./cliente.sh [IP_SERVIDOR]
set -euo pipefail
HERE="$(cd "$(dirname "$0")/.." && pwd)"
IP="${1:-192.168.56.101}"
cd "$HERE/src"
exec java -cp . mx.ipn.esimecu.rpc.ClienteRMI "$IP"
