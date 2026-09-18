package py.una.reservatech.server;

import py.una.reservatech.Configuracion;
import py.una.reservatech.bd.ReservaTechSchema;
import py.una.reservatech.server.tcp.TCPMultiServer;

public class ReservaTech {
    public static void main(String[] args) {
        try {
            ReservaTechSchema.inicializar();
            int puerto = Configuracion.entero("RESERVATECH_TCP_PORT", 6000);
            System.out.println("Base de datos ReservaTech lista.");
            new TCPMultiServer(puerto).ejecutar();
        } catch (Exception e) {
            System.err.println("No se pudo iniciar ReservaTech: " + e.getMessage());
            e.printStackTrace();
            System.exit(1);
        }
    }
}

