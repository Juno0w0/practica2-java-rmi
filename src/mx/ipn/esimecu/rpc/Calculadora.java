package mx.ipn.esimecu.rpc;

import java.rmi.Remote;
import java.rmi.RemoteException;

/**
 * Interfaz remota (IDL de Java RMI): describe el contrato del servicio.
 * Todo metodo remoto debe declarar throws RemoteException.
 */
public interface Calculadora extends Remote {
    double sumar(double a, double b)       throws RemoteException;
    double restar(double a, double b)      throws RemoteException;
    double multiplicar(double a, double b) throws RemoteException;
    double dividir(double a, double b)     throws RemoteException;
    String quienSoy()                      throws RemoteException;
}
