package py.una.reservatech.client;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;
import java.nio.charset.StandardCharsets;

import py.una.reservatech.Configuracion;

public class ReservaTechClient {
    public static void main(String[] args) throws Exception {
        if (args.length > 0) {
            enviar(String.join(" ", args));
            return;
        }

        System.out.println("Cliente ReservaTech. Escriba un comando o SALIR.");
        System.out.println("Ejemplos:");
        System.out.println("  LISTAR_CANCHAS");
        System.out.println("  LISTAR_DISPONIBILIDAD|1|2026-09-18");
        System.out.println("  CONSULTAR|1|2026-09-18|18:00|19:00");
        System.out.println("  RESERVAR|1|2026-09-18|18:00|19:00|Juan Perez");

        BufferedReader consola = new BufferedReader(
                new InputStreamReader(System.in, StandardCharsets.UTF_8));
        while (true) {
            System.out.print("> ");
            String comando = consola.readLine();
            if (comando == null || "SALIR".equalsIgnoreCase(comando.trim())) {
                break;
            }
            enviar(comando);
        }
    }

    private static void enviar(String comando) throws Exception {
        String host = Configuracion.valor("RESERVATECH_HOST", "localhost");
        int puerto = Configuracion.entero("RESERVATECH_TCP_PORT", 6000);
        try (Socket socket = new Socket(host, puerto);
                PrintWriter salida = new PrintWriter(socket.getOutputStream(), true);
                BufferedReader entrada = new BufferedReader(
                        new InputStreamReader(socket.getInputStream(), StandardCharsets.UTF_8))) {
            salida.println(comando);
            System.out.println(entrada.readLine());
        }
    }
}
