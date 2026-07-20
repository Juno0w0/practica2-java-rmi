#!/usr/bin/env bash
# Arranca el servidor RMI sobre TLS. Uso: ./servidor-tls.sh [IP_ANUNCIADA]
set -euo pipefail
HERE="$(cd "$(dirname "$0")/.." && pwd)"
IP="${1:-192.168.56.101}"
cd "$HERE/src"
exec java -Djava.rmi.server.hostname="$IP" \
     -Djavax.net.ssl.keyStore="$HERE/tls/server.jks" \
     -Djavax.net.ssl.keyStorePassword=changeit \
     mx.ipn.esimecu.rpc.ServidorRMITLS
