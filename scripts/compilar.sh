#!/usr/bin/env bash
# Compila las clases Java RMI (base + TLS).
set -euo pipefail
HERE="$(cd "$(dirname "$0")/.." && pwd)"
cd "$HERE/src"
javac mx/ipn/esimecu/rpc/*.java
echo "Compilado en $HERE/src"
ls mx/ipn/esimecu/rpc/*.class
