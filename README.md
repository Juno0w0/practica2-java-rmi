# Práctica de laboratorio 2 — Java RMI

**Sistemas Distribuidos — 8.º semestre, Ing. en Computación, ESIME-CU IPN**

Servicio distribuido nativo de Java usando **Remote Method Invocation (RMI)**: una
Calculadora remota publicada en el `rmiregistry` e invocada por un cliente como si sus
métodos fueran locales. Incluye el reto de extensión: **RMI sobre SSL/TLS** con certificado
autofirmado.

Probado con **OpenJDK 25** (servidor, VM Fedora 44) y **OpenJDK 21** (cliente, host Arch).

---

## Mapeo a los cinco componentes de RPC

| Componente RPC | Realización en Java RMI |
|---|---|
| **Cliente** | `ClienteRMI` invoca métodos como si la calculadora estuviese en memoria. |
| **Stub del cliente** | Proxy dinámico generado por la JVM en `Naming.lookup`/`registry.lookup`; serializa argumentos. |
| **RPC runtime** | Transporte **JRMP** sobre TCP, `rmiregistry` (resolución de nombres) y el thread-pool de `UnicastRemoteObject`. |
| **Stub del servidor** | Mecanismo interno de `UnicastRemoteObject` que recibe la invocación y la despacha por reflexión. |
| **Servidor** | Objeto `CalculadoraImpl` que ejecuta la operación y retorna el resultado. |

---

## Estructura del repositorio

```
practica2-java-rmi/
├── README.md
├── .gitignore
├── src/mx/ipn/esimecu/rpc/
│   ├── Calculadora.java        # interfaz remota (extiende java.rmi.Remote)
│   ├── CalculadoraImpl.java    # implementacion (JRMP en claro y SSL/TLS)
│   ├── ServidorRMI.java        # servidor en claro
│   ├── ClienteRMI.java         # cliente en claro
│   ├── ServidorRMITLS.java     # servidor sobre SSL/TLS (reto)
│   └── ClienteRMITLS.java      # cliente sobre SSL/TLS (reto)
└── scripts/
    ├── compilar.sh
    ├── generar-certs.sh        # keytool: keystore + truststore
    ├── servidor.sh             # arranca servidor en claro
    ├── servidor-tls.sh         # arranca servidor TLS
    ├── cliente.sh              # cliente en claro
    └── cliente-tls.sh          # cliente TLS
```

---

## Prerrequisitos

- JDK 19 o superior (`javac`, `java`, `keytool`).
- Puerto **1099/TCP** accesible entre cliente y servidor.
- Para el escenario de dos máquinas: conectividad IP directa (p. ej. red host-only de
  VirtualBox `192.168.56.0/24`).

> Nota: `rmic` no es necesario (los stubs se generan dinámicamente vía
> `UnicastRemoteObject`; `rmic` fue eliminado en JDK 15).

---

## Compilación

```bash
./scripts/compilar.sh
```

---

## Ejecución en una sola máquina (localhost)

```bash
# Terminal 1 (servidor)
cd src && java mx.ipn.esimecu.rpc.ServidorRMI

# Terminal 2 (cliente)
cd src && java mx.ipn.esimecu.rpc.ClienteRMI
```

---

## Ejecución en dos máquinas (servidor y cliente separados)

La rúbrica otorga la calificación máxima solo si funciona **entre dos hosts**.

### Detalle clave: `java.rmi.server.hostname`
RMI **incrusta la dirección del servidor en el stub**. Por defecto usa
`InetAddress.getLocalHost()`, que suele resolver a `127.0.0.1` (loopback), y entonces el
cliente remoto recibe un stub inalcanzable y falla con `ConnectException`. Por eso hay que
anunciar la IP real con `-Djava.rmi.server.hostname=<IP>`.

### Detalle clave: puerto fijo
El objeto remoto se exporta en el **puerto 1099** (mismo que el registro, vía
`super(1099)` en `CalculadoraImpl`), de modo que **una sola regla de firewall** basta.
Sin esto, RMI exporta el objeto en un puerto aleatorio que el firewall bloquearía tras el
`lookup`.

### Pasos (ejemplo con host-only, servidor = 192.168.56.101)

```bash
# --- En el SERVIDOR (VM Fedora) ---
sudo firewall-cmd --add-port=1099/tcp --permanent && sudo firewall-cmd --reload
cd src && java -Djava.rmi.server.hostname=192.168.56.101 mx.ipn.esimecu.rpc.ServidorRMI
#   o bien:  ./scripts/servidor.sh 192.168.56.101

# --- En el CLIENTE (otro host) ---
cd src && java mx.ipn.esimecu.rpc.ClienteRMI 192.168.56.101
#   o bien:  ./scripts/cliente.sh 192.168.56.101
```

El cliente mostrará `IP RMI anunciada: 192.168.56.101`, confirmando que el stub apunta a la
IP real y no a loopback.

### Verificación del tráfico (handshake JRMP)
```bash
# En el servidor, antes de correr el cliente:
sudo tcpdump -i enp0s8 -nn -A 'tcp port 1099'
# Se observa el magic "JRMI" del protocolo JRMP en texto claro.
```

---

## Reto de extensión — RMI sobre SSL/TLS

Cifra todo el tráfico JRMP con `SslRMIClientSocketFactory` / `SslRMIServerSocketFactory`
y un certificado autofirmado. Es puro JDK, sin dependencias externas.

```bash
# 1) Generar keystore (servidor) y truststore (cliente)
./scripts/generar-certs.sh 192.168.56.101

# 2) Servidor TLS (en la VM). Copia tls/server.jks al servidor.
./scripts/servidor-tls.sh 192.168.56.101

# 3) Cliente TLS (en el otro host). Copia tls/client-truststore.jks al cliente.
./scripts/cliente-tls.sh 192.168.56.101
```

### Evidencias del reto
- **Éxito TLS:** el cliente TLS conecta y calcula normalmente.
- **Prueba negativa (TLS-only):** un cliente en claro contra el servidor TLS falla con
  `ConnectIOException: non-JRMP server at remote endpoint`, demostrando que el canal está
  cifrado.
- **Contraste en tcpdump:** con TLS **ya no aparece el magic `JRMI` en claro**; se observan
  registros TLS (`16 03 ...` handshake, `17 03 ...` datos cifrados).

Comandos `keytool` usados (documentados en `scripts/generar-certs.sh`):
```bash
keytool -genkeypair -alias calcrmi -keyalg RSA -keysize 2048 -validity 365 \
  -dname "CN=192.168.56.101, OU=ESIME, O=IPN, L=CDMX, C=MX" \
  -ext "SAN=ip:192.168.56.101,dns:localhost" \
  -keystore server.jks -storepass changeit -keypass changeit
keytool -exportcert -alias calcrmi -keystore server.jks -storepass changeit -rfc -file calcrmi.crt
keytool -importcert -alias calcrmi -file calcrmi.crt -keystore client-truststore.jks -storepass changeit -noprompt
```

---

## Solución de problemas

| Síntoma | Causa | Solución |
|---|---|---|
| `ConnectException: Connection refused` en el cliente | El stub anuncia `127.0.0.1` | Fijar `-Djava.rmi.server.hostname=<IP real>` |
| El cliente se cuelga tras `lookup` | El objeto se exportó en puerto aleatorio bloqueado | Exportar en puerto fijo (`super(1099)`) y abrir 1099 |
| `ConnectIOException: non-JRMP server` | Cliente en claro contra servidor TLS | Usar el cliente TLS con su truststore |
| `ConnectException` entre hosts pese a todo | Firewall | `sudo firewall-cmd --add-port=1099/tcp` |
