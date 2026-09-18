package py.una.reservatech.client;

import java.io.IOException;
import java.net.*;
import java.nio.charset.StandardCharsets;
import org.json.simple.JSONObject;
import org.json.simple.parser.JSONParser;
import org.json.simple.parser.ParseException;
import py.una.reservatech.Configuracion;
import py.una.reservatech.entidad.Clima;

/** Compatible con ConsultaClimaController y UDPServer del ProyectoJava.rar original. */
public class ClimaTechClient {
    private final String host;
    private final int puerto;
    private final int timeout;

    public ClimaTechClient() {
        this(Configuracion.valor("CLIMATECH_HOST", "localhost"),
             Configuracion.entero("CLIMATECH_UDP_PORT", 5001),
             Configuracion.entero("CLIMATECH_TIMEOUT_MS", 10000));
    }

    public ClimaTechClient(String host, int puerto, int timeout) {
        this.host = host;
        this.puerto = puerto;
        this.timeout = timeout;
    }

    @SuppressWarnings("unchecked")
    static String solicitud(double latitud, double longitud) {
        if (!Double.isFinite(latitud) || !Double.isFinite(longitud)
                || Math.abs(latitud) > 90 || Math.abs(longitud) > 180) {
            throw new IllegalArgumentException("Coordenadas invalidas");
        }
        JSONObject ubicacion = new JSONObject();
        // Double garantiza decimales incluso en coordenadas enteras:
        // el controlador original castea directamente a Double.
        ubicacion.put("latitud", latitud);
        ubicacion.put("longitud", longitud);
        JSONObject solicitud = new JSONObject();
        solicitud.put("servicio", "clima_actual");
        solicitud.put("ubicacion", ubicacion);
        solicitud.put("unidad_temperatura", "celsius");
        return solicitud.toJSONString();
    }

    public Clima consultarClima(double latitud, double longitud) throws IOException {
        byte[] datos = solicitud(latitud, longitud).getBytes(StandardCharsets.UTF_8);
        try (DatagramSocket socket = new DatagramSocket()) {
            socket.connect(InetAddress.getByName(host), puerto);
            socket.setSoTimeout(timeout);
            socket.send(new DatagramPacket(datos, datos.length));
            byte[] buffer = new byte[65507];
            DatagramPacket respuesta = new DatagramPacket(buffer, buffer.length);
            try {
                socket.receive(respuesta);
            } catch (SocketTimeoutException e) {
                throw new IOException("ClimaTech no respondio dentro del tiempo esperado", e);
            }
            return leerRespuesta(new String(respuesta.getData(), 0,
                    respuesta.getLength(), StandardCharsets.UTF_8));
        }
    }

    static Clima leerRespuesta(String texto) throws IOException {
        try {
            Object parsed = new JSONParser().parse(texto);
            if (!(parsed instanceof JSONObject)) {
                throw new IOException("ClimaTech debe devolver un objeto JSON");
            }
            JSONObject obj = (JSONObject) parsed;
            if (obj.containsKey("error")) {
                throw new IOException("ClimaTech informo: " + obj.get("error"));
            }
            Clima clima = new Clima();
            clima.setUbicacion(cadena(obj, "ubicacion"));
            clima.setFechaHoraMedicion(cadena(obj, "fecha_hora_medicion"));
            clima.setTemperatura(numero(obj, "temperatura"));
            clima.setSensacionTermica(numero(obj, "sensacion_termica"));
            clima.setCondicion(cadena(obj, "condicion"));
            double lluvia = numero(obj, "probabilidad_lluvia");
            if (lluvia < 0 || lluvia > 100 || lluvia != Math.rint(lluvia)) {
                throw new IOException("Probabilidad de lluvia invalida");
            }
            clima.setProbabilidadLluvia((int) lluvia);
            // El contrato original NO devuelve id_estacion. No lo inventamos.
            return clima;
        } catch (ParseException e) {
            throw new IOException("ClimaTech devolvio JSON invalido", e);
        }
    }

    private static String cadena(JSONObject obj, String key) throws IOException {
        Object value = obj.get(key);
        if (!(value instanceof String) || ((String) value).trim().isEmpty()) {
            throw new IOException("Campo ausente o invalido: " + key);
        }
        return (String) value;
    }

    private static double numero(JSONObject obj, String key) throws IOException {
        Object value = obj.get(key);
        if (!(value instanceof Number) || !Double.isFinite(((Number) value).doubleValue())) {
            throw new IOException("Campo numerico ausente o invalido: " + key);
        }
        return ((Number) value).doubleValue();
    }
}
