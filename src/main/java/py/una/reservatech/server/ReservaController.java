package py.una.reservatech.server;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeParseException;
import java.util.List;

import py.una.reservatech.entidad.Cancha;
import py.una.reservatech.entidad.Disponibilidad;
import py.una.reservatech.servicio.ReservaService;

public class ReservaController {
    private final ReservaService servicio = new ReservaService();

    public String procesar(String solicitud) {
        try {
            if (solicitud == null || solicitud.trim().isEmpty()) {
                return error("La solicitud esta vacia");
            }
            String[] partes = solicitud.trim().split("\\|", -1);
            String comando = partes[0].toUpperCase();

            if ("SALUD".equals(comando)) {
                return "OK|SERVICIO=ReservaTech";
            }
            if ("LISTAR_CANCHAS".equals(comando)) {
                return listarCanchas();
            }
            if ("LISTAR_DISPONIBILIDAD".equals(comando)) {
                exigir(partes, 3, "LISTAR_DISPONIBILIDAD|idCancha|AAAA-MM-DD");
                return listarDisponibilidad(Integer.parseInt(partes[1]), LocalDate.parse(partes[2]));
            }
            if ("CONSULTAR".equals(comando)) {
                exigir(partes, 5, "CONSULTAR|idCancha|AAAA-MM-DD|HH:mm|HH:mm");
                return servicio.puedeAlquilar(Integer.parseInt(partes[1]), LocalDate.parse(partes[2]),
                        LocalTime.parse(partes[3]), LocalTime.parse(partes[4])).comoRespuesta();
            }
            if ("RESERVAR".equals(comando)) {
                exigir(partes, 6, "RESERVAR|idCancha|AAAA-MM-DD|HH:mm|HH:mm|cliente");
                return servicio.reservar(Integer.parseInt(partes[1]), LocalDate.parse(partes[2]),
                        LocalTime.parse(partes[3]), LocalTime.parse(partes[4]), partes[5]).comoRespuesta();
            }
            return error("Comando desconocido");
        } catch (DateTimeParseException e) {
            return error("Fecha u hora invalida. Use AAAA-MM-DD y HH:mm");
        } catch (NumberFormatException e) {
            return error("El ID de cancha debe ser numerico");
        } catch (IllegalArgumentException e) {
            return error(e.getMessage());
        } catch (Exception e) {
            e.printStackTrace();
            return error("No se pudo procesar la solicitud: " + e.getMessage());
        }
    }

    private String listarCanchas() throws Exception {
        List<Cancha> canchas = servicio.listarCanchas();
        StringBuilder respuesta = new StringBuilder("OK|CANCHAS=");
        for (int i = 0; i < canchas.size(); i++) {
            Cancha cancha = canchas.get(i);
            if (i > 0) {
                respuesta.append(';');
            }
            respuesta.append(cancha.getIdCancha()).append(',')
                    .append(limpio(cancha.getNombre())).append(',')
                    .append(limpio(cancha.getUbicacion())).append(',')
                    .append(limpio(cancha.getIdEstacionClima()));
        }
        return respuesta.toString();
    }

    private String listarDisponibilidad(int idCancha, LocalDate fecha) throws Exception {
        List<Disponibilidad> lista = servicio.listarDisponibilidades(idCancha, fecha);
        StringBuilder respuesta = new StringBuilder("OK|BLOQUES=");
        for (int i = 0; i < lista.size(); i++) {
            Disponibilidad disponibilidad = lista.get(i);
            if (i > 0) {
                respuesta.append(';');
            }
            respuesta.append(disponibilidad.getHoraInicio()).append('-')
                    .append(disponibilidad.getHoraFin()).append(',')
                    .append(disponibilidad.isDisponible());
        }
        return respuesta.toString();
    }

    private void exigir(String[] partes, int cantidad, String formato) {
        if (partes.length != cantidad) {
            throw new IllegalArgumentException("Formato esperado: " + formato);
        }
    }

    private String error(String mensaje) {
        return "ERROR|" + limpio(mensaje);
    }

    private String limpio(String valor) {
        return valor == null ? "" : valor.replace('|', '/').replace(';', ',')
                .replace('\n', ' ').replace('\r', ' ');
    }
}
