package py.una.reservatech.client;

import org.junit.Test;
import static org.junit.Assert.*;
import org.json.simple.JSONObject;
import org.json.simple.parser.JSONParser;
import java.io.IOException;
import java.net.*;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.*;

public class ClimaTechClientTest {
    private static final String RESPUESTA = "{\"ubicacion\":\"Estación Asunción Centro\","
        + "\"fecha_hora_medicion\":\"2026-09-17 12:00:00.0\",\"temperatura\":28,"
        + "\"sensacion_termica\":30.5,\"condicion\":\"Parcialmente nublado\",\"probabilidad_lluvia\":10}";

    @Test public void contratoOriginalYTransporteUdp() throws Exception {
        ExecutorService executor = Executors.newSingleThreadExecutor();
        try (DatagramSocket servidor = new DatagramSocket(0)) {
            servidor.setSoTimeout(2000);
            Future<?> tarea = executor.submit(() -> {
                try {
                    DatagramPacket request = new DatagramPacket(new byte[1024], 1024);
                    servidor.receive(request);
                    JSONObject json = (JSONObject) new JSONParser().parse(
                        new String(request.getData(), 0, request.getLength(), StandardCharsets.UTF_8));
                    assertEquals("clima_actual", json.get("servicio"));
                    assertEquals("celsius", json.get("unidad_temperatura"));
                    JSONObject ubicacion = (JSONObject) json.get("ubicacion");
                    assertEquals(Double.valueOf(-25), (Double) ubicacion.get("latitud"));
                    assertEquals(Double.valueOf(-57), (Double) ubicacion.get("longitud"));
                    byte[] response = RESPUESTA.getBytes(StandardCharsets.UTF_8);
                    servidor.send(new DatagramPacket(response, response.length, request.getAddress(), request.getPort()));
                } catch (Exception e) { throw new RuntimeException(e); }
            });
            var clima = new ClimaTechClient("127.0.0.1", servidor.getLocalPort(), 2000)
                .consultarClima(-25, -57);
            tarea.get(3, TimeUnit.SECONDS);
            assertEquals("Estación Asunción Centro", clima.getUbicacion());
            assertEquals(28, clima.getTemperatura(), 0);
            assertEquals(30.5, clima.getSensacionTermica(), 0);
            assertEquals(10, clima.getProbabilidadLluvia());
            assertNull(clima.getIdEstacion());
        } finally { executor.shutdownNow(); }
    }
    @Test public void rechazaErrorYRespuestaIncompleta() {
        for (String json : new String[] {
                "{\"error\":\"No se pudo procesar la solicitud\"}", "{}", "no JSON",
                RESPUESTA.replace("\"probabilidad_lluvia\":10", "\"probabilidad_lluvia\":101")}) {
            assertThrows(IOException.class, () -> ClimaTechClient.leerRespuesta(json));
        }
    }
    @Test public void timeoutNoPermiteUsarClimaInventado() throws Exception {
        try (DatagramSocket silencioso = new DatagramSocket(0)) {
            assertThrows(IOException.class, () -> new ClimaTechClient(
                "127.0.0.1", silencioso.getLocalPort(), 100).consultarClima(-25, -57));
        }
    }
}
