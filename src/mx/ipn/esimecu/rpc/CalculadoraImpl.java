package mx.ipn.esimecu.rpc;

import java.net.InetAddress;
import java.rmi.RemoteException;
import java.rmi.server.RMIClientSocketFactory;
import java.rmi.server.RMIServerSocketFactory;
import java.rmi.server.UnicastRemoteObject;

/**
 * Implementacion del servicio remoto (el "servidor" en el modelo RPC).
 * Ofrece dos formas de exportacion:
 *  - super(1099): JRMP en claro (practica base).
 *  - super(1099, csf, ssf): JRMP sobre SSL/TLS (reto de extension).
 */
public class CalculadoraImpl extends UnicastRemoteObject implements Calculadora {

    private static final long serialVersionUID = 1L;

    // Exportacion en claro (puerto compartido con el registro)
    protected CalculadoraImpl() throws RemoteException { super(1099); }

    // Exportacion sobre SSL/TLS con factories de sockets
    protected CalculadoraImpl(RMIClientSocketFactory csf,
                              RMIServerSocketFactory ssf) throws RemoteException {
        super(1099, csf, ssf);
    }

    @Override public double sumar(double a, double b)       { return a + b; }
    @Override public double restar(double a, double b)      { return a - b; }
    @Override public double multiplicar(double a, double b) { return a * b; }

    @Override
    public double dividir(double a, double b) throws RemoteException {
        if (b == 0.0) throw new RemoteException("Division entre cero");
        return a / b;
    }

    @Override
    public String quienSoy() throws RemoteException {
        try {
            String rmiHost = System.getProperty("java.rmi.server.hostname", "no-fijado");
            return "Calculadora remota en " + InetAddress.getLocalHost()
                 + " | IP RMI anunciada: " + rmiHost;
        } catch (Exception e) {
            throw new RemoteException("No se pudo resolver el host", e);
        }
    }
}
