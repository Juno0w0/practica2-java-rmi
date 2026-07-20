package mx.ipn.esimecu.rpc;

import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;
import javax.rmi.ssl.SslRMIClientSocketFactory;

/**
 * Cliente RMI sobre SSL/TLS. Obtiene el registro por un socket SSL y
 * resuelve el objeto remoto. Requiere -Djavax.net.ssl.trustStore con el
 * certificado del servidor.
 */
public class ClienteRMITLS {
    public static void main(String[] args) throws Exception {
        String host = args.length > 0 ? args[0] : "localhost";
        Registry reg = LocateRegistry.getRegistry(host, 1099, new SslRMIClientSocketFactory());
        Calculadora c = (Calculadora) reg.lookup("CalculadoraIPN");

        System.out.println("Conectado (TLS) a " + c.quienSoy());
        System.out.println("3 + 4   = " + c.sumar(3, 4));
        System.out.println("10 - 6  = " + c.restar(10, 6));
        System.out.println("7 * 8   = " + c.multiplicar(7, 8));
        try {
            System.out.println("5 / 0   = " + c.dividir(5, 0));
        } catch (Exception e) {
            System.out.println("Error remoto controlado: " + e.getMessage());
        }
    }
}
