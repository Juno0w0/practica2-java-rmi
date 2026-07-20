#!/usr/bin/env bash
# Ejecuta el cliente RMI sobre TLS. Uso: ./cliente-tls.sh [IP_SERVIDOR]
# Requiere el truststore en tls/client-truststore.jks (ver generar-certs.sh).
set -euo pipefail
HERE="$(cd "$(dirname "$0")/.." && pwd)"
IP="${1:-192.168.56.101}"
cd "$HERE/src"
exec java -Djavax.net.ssl.trustStore="$HERE/tls/client-truststore.jks" \
     -Djavax.net.ssl.trustStorePassword=changeit \
     -cp . mx.ipn.esimecu.rpc.ClienteRMITLS "$IP"
