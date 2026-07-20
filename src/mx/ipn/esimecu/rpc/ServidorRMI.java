package mx.ipn.esimecu.rpc;

import java.rmi.Naming;
import java.rmi.registry.LocateRegistry;

/**
 * Arranca el registro RMI (servicio de nombres) en el puerto 1099
 * y publica el objeto remoto bajo el nombre CalculadoraIPN.
 */
public class ServidorRMI {
    public static void main(String[] args) throws Exception {
        // En despliegue multi-host, descomentar y fijar la IP del servidor:
        // System.setProperty("java.rmi.server.hostname", "192.168.1.20");

        LocateRegistry.createRegistry(1099);   // rmiregistry embebido en el proceso
        Calculadora servicio = new CalculadoraImpl();
        Naming.rebind("rmi://localhost:1099/CalculadoraIPN", servicio);
        System.out.println("Servidor RMI listo en rmi://localhost:1099/CalculadoraIPN");
    }
}
