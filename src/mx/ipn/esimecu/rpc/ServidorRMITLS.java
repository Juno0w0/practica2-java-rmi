package mx.ipn.esimecu.rpc;

import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;
import javax.rmi.ssl.SslRMIClientSocketFactory;
import javax.rmi.ssl.SslRMIServerSocketFactory;

/**
 * Servidor RMI sobre SSL/TLS. El registro y el objeto remoto se exportan
 * con SslRMI*SocketFactory, de modo que TODO el trafico JRMP viaja cifrado.
 * Requiere -Djavax.net.ssl.keyStore y -Djavax.net.ssl.keyStorePassword.
 */
public class ServidorRMITLS {
    public static void main(String[] args) throws Exception {
        SslRMIClientSocketFactory csf = new SslRMIClientSocketFactory();
        SslRMIServerSocketFactory ssf = new SslRMIServerSocketFactory();

        // Registro RMI con sockets SSL en 1099
        Registry reg = LocateRegistry.createRegistry(1099, csf, ssf);
        Calculadora servicio = new CalculadoraImpl(csf, ssf);
        reg.rebind("CalculadoraIPN", servicio);

        System.out.println("Servidor RMI/TLS listo en 1099 (SSL) - objeto CalculadoraIPN");
    }
}
