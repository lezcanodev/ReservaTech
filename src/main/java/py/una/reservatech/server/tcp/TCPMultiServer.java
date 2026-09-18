package py.una.reservatech.server.tcp;

import java.net.ServerSocket;
import java.net.Socket;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import py.una.reservatech.server.ReservaController;

public class TCPMultiServer {
    private final int puerto;
    private final ExecutorService ejecutor = Executors.newFixedThreadPool(10);
    private final ReservaController controlador = new ReservaController();

    public TCPMultiServer(int puerto) {
        this.puerto = puerto;
    }

    public void ejecutar() throws Exception {
        try (ServerSocket servidor = new ServerSocket(puerto)) {
            System.out.println("ReservaTech TCP escuchando en el puerto " + puerto);
            while (true) {
                Socket cliente = servidor.accept();
                ejecutor.submit(new TCPServerHilo(cliente, controlador));
            }
        } finally {
            ejecutor.shutdown();
        }
    }
}

