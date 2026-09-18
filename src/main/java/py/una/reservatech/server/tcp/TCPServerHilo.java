package py.una.reservatech.server.tcp;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;
import java.nio.charset.StandardCharsets;

import py.una.reservatech.server.ReservaController;

public class TCPServerHilo implements Runnable {
    private final Socket socket;
    private final ReservaController controlador;

    public TCPServerHilo(Socket socket, ReservaController controlador) {
        this.socket = socket;
        this.controlador = controlador;
    }

    @Override
    public void run() {
        try (Socket cliente = socket;
                BufferedReader entrada = new BufferedReader(
                        new InputStreamReader(cliente.getInputStream(), StandardCharsets.UTF_8));
                PrintWriter salida = new PrintWriter(cliente.getOutputStream(), true)) {
            String solicitud = entrada.readLine();
            salida.println(controlador.procesar(solicitud));
        } catch (Exception e) {
            System.err.println("Error atendiendo cliente: " + e.getMessage());
        }
    }
}

