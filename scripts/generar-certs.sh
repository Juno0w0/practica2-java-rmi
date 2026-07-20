#!/usr/bin/env bash
# Genera el keystore del servidor y el truststore del cliente (reto TLS).
# Uso: ./generar-certs.sh [IP_SERVIDOR]   (por defecto 192.168.56.101)
set -euo pipefail
HERE="$(cd "$(dirname "$0")/.." && pwd)"
IP="${1:-192.168.56.101}"
PASS="changeit"
OUT="$HERE/tls"
mkdir -p "$OUT"; cd "$OUT"
rm -f server.jks calcrmi.crt client-truststore.jks

# Par de claves + certificado autofirmado (CN e IP en SAN)
keytool -genkeypair -alias calcrmi -keyalg RSA -keysize 2048 -validity 365 \
  -dname "CN=$IP, OU=ESIME, O=IPN, L=CDMX, C=MX" \
  -ext "SAN=ip:$IP,dns:localhost" \
  -keystore server.jks -storepass "$PASS" -keypass "$PASS"

# Exportar el certificado e importarlo al truststore del cliente
keytool -exportcert -alias calcrmi -keystore server.jks -storepass "$PASS" -rfc -file calcrmi.crt
keytool -importcert -alias calcrmi -file calcrmi.crt -keystore client-truststore.jks -storepass "$PASS" -noprompt

echo "Generados en $OUT: server.jks, calcrmi.crt, client-truststore.jks"
