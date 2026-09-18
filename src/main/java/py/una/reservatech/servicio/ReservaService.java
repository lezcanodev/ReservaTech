package py.una.reservatech.servicio;

import java.io.IOException;
import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

import py.una.reservatech.bd.Bd;
import py.una.reservatech.bd.CanchaDAO;
import py.una.reservatech.bd.ConsultaClimaDAO;
import py.una.reservatech.bd.DisponibilidadDAO;
import py.una.reservatech.bd.ReservaDAO;
import py.una.reservatech.client.ClimaTechClient;
import py.una.reservatech.entidad.Cancha;
import py.una.reservatech.entidad.Clima;
import py.una.reservatech.entidad.Disponibilidad;
import py.una.reservatech.entidad.ResultadoConsulta;

public class ReservaService {
    private final CanchaDAO canchaDAO = new CanchaDAO();
    private final DisponibilidadDAO disponibilidadDAO = new DisponibilidadDAO();
    private final ConsultaClimaDAO consultaClimaDAO = new ConsultaClimaDAO();
    private final ReservaDAO reservaDAO = new ReservaDAO();
    private final ClimaTechClient climaTechClient = new ClimaTechClient();

    public List<Cancha> listarCanchas() throws SQLException {
        return canchaDAO.listarActivas();
    }

    public List<Disponibilidad> listarDisponibilidades(int idCancha, LocalDate fecha) throws SQLException {
        return disponibilidadDAO.listar(idCancha, fecha);
    }

    public ResultadoConsulta puedeAlquilar(int idCancha, LocalDate fecha, LocalTime inicio, LocalTime fin)
            throws SQLException {
        validarHorario(fecha, inicio, fin);
        ResultadoConsulta resultado = new ResultadoConsulta();
        Cancha cancha = canchaDAO.buscarPorId(idCancha);
        resultado.setCancha(cancha);

        if (cancha == null || !cancha.isActiva()) {
            resultado.setMotivo("La cancha no existe o no esta activa");
            return resultado;
        }

        Disponibilidad disponibilidad = disponibilidadDAO.buscarDisponibilidad(idCancha, fecha, inicio, fin);
        resultado.setDisponibilidad(disponibilidad);
        boolean disponible = disponibilidad != null && disponibilidad.isDisponible();
        resultado.setDisponible(disponible);
        if (!disponible) {
            resultado.setMotivo(disponibilidad == null
                    ? "No existe un bloque para la fecha y el horario solicitados"
                    : "El bloque horario ya esta ocupado");
            return resultado;
        }

        Clima clima;
        try {
            clima = climaTechClient.consultarClima(cancha.getLatitud(), cancha.getLongitud());
        } catch (IOException e) {
            resultado.setMotivo("No se pudo consultar ClimaTech: " + e.getMessage());
            return resultado;
        }
        resultado.setClima(clima);

        EvaluacionClima evaluacion = EvaluadorClima.evaluar(clima);
        resultado.setClimaAdecuado(evaluacion.isAdecuado());
        resultado.setMotivo(evaluacion.getMotivo());
        resultado.setPuedeAlquilar(disponible && evaluacion.isAdecuado());

        long idConsulta = consultaClimaDAO.guardar(cancha, fecha, inicio, fin, clima,
                evaluacion.isAdecuado(), evaluacion.getMotivo());
        resultado.setIdConsultaClima(idConsulta);
        return resultado;
    }

    public ResultadoConsulta reservar(int idCancha, LocalDate fecha, LocalTime inicio,
            LocalTime fin, String cliente) throws SQLException {
        if (cliente == null || cliente.trim().isEmpty()) {
            throw new IllegalArgumentException("El nombre del cliente es obligatorio");
        }

        ResultadoConsulta resultado = puedeAlquilar(idCancha, fecha, inicio, fin);
        if (!resultado.isPuedeAlquilar()) {
            return resultado;
        }

        try (Connection conexion = Bd.conectar()) {
            conexion.setAutoCommit(false);
            try {
                boolean ocupado = disponibilidadDAO.marcarOcupado(
                        conexion, resultado.getDisponibilidad().getIdDisponibilidad());
                if (!ocupado) {
                    conexion.rollback();
                    resultado.setDisponible(false);
                    resultado.setPuedeAlquilar(false);
                    resultado.setMotivo("Otro cliente reservo el horario antes de confirmar");
                    return resultado;
                }

                long idReserva = reservaDAO.crear(conexion, idCancha,
                        resultado.getDisponibilidad().getIdDisponibilidad(),
                        resultado.getIdConsultaClima(), cliente.trim());
                conexion.commit();
                resultado.setIdReserva(idReserva);
                resultado.setDisponible(false);
                resultado.setMotivo("Reserva confirmada");
                return resultado;
            } catch (SQLException e) {
                conexion.rollback();
                throw e;
            } finally {
                conexion.setAutoCommit(true);
            }
        }
    }

    private void validarHorario(LocalDate fecha, LocalTime inicio, LocalTime fin) {
        if (fecha == null || inicio == null || fin == null) {
            throw new IllegalArgumentException("Fecha y horario son obligatorios");
        }
        if (!fin.isAfter(inicio)) {
            throw new IllegalArgumentException("La hora final debe ser posterior a la hora inicial");
        }
    }
}
