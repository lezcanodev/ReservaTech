package py.una.reservatech.bd;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Time;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

import py.una.reservatech.entidad.Disponibilidad;

public class DisponibilidadDAO {
    public boolean estaDisponible(int idCancha, LocalDate fecha, LocalTime inicio, LocalTime fin)
            throws SQLException {
        Disponibilidad disponibilidad = buscarDisponibilidad(idCancha, fecha, inicio, fin);
        return disponibilidad != null && disponibilidad.isDisponible();
    }

    public Disponibilidad buscarDisponibilidad(int idCancha, LocalDate fecha, LocalTime inicio, LocalTime fin)
            throws SQLException {
        String sql = "SELECT id_disponibilidad, id_cancha, fecha, hora_inicio, hora_fin, disponible "
                + "FROM disponibilidades WHERE id_cancha = ? AND fecha = ? "
                + "AND hora_inicio = ? AND hora_fin = ?";
        try (Connection conexion = Bd.conectar(); PreparedStatement sentencia = conexion.prepareStatement(sql)) {
            sentencia.setInt(1, idCancha);
            sentencia.setDate(2, Date.valueOf(fecha));
            sentencia.setTime(3, Time.valueOf(inicio));
            sentencia.setTime(4, Time.valueOf(fin));
            try (ResultSet resultado = sentencia.executeQuery()) {
                return resultado.next() ? mapear(resultado) : null;
            }
        }
    }

    public List<Disponibilidad> listar(int idCancha, LocalDate fecha) throws SQLException {
        String sql = "SELECT id_disponibilidad, id_cancha, fecha, hora_inicio, hora_fin, disponible "
                + "FROM disponibilidades WHERE id_cancha = ? AND fecha = ? ORDER BY hora_inicio";
        List<Disponibilidad> lista = new ArrayList<Disponibilidad>();
        try (Connection conexion = Bd.conectar(); PreparedStatement sentencia = conexion.prepareStatement(sql)) {
            sentencia.setInt(1, idCancha);
            sentencia.setDate(2, Date.valueOf(fecha));
            try (ResultSet resultado = sentencia.executeQuery()) {
                while (resultado.next()) {
                    lista.add(mapear(resultado));
                }
            }
        }
        return lista;
    }

    public boolean marcarOcupado(Connection conexion, long idDisponibilidad) throws SQLException {
        String sql = "UPDATE disponibilidades SET disponible = FALSE "
                + "WHERE id_disponibilidad = ? AND disponible = TRUE";
        try (PreparedStatement sentencia = conexion.prepareStatement(sql)) {
            sentencia.setLong(1, idDisponibilidad);
            return sentencia.executeUpdate() == 1;
        }
    }

    public boolean marcarDisponible(long idDisponibilidad) throws SQLException {
        String sql = "UPDATE disponibilidades SET disponible = TRUE WHERE id_disponibilidad = ?";
        try (Connection conexion = Bd.conectar(); PreparedStatement sentencia = conexion.prepareStatement(sql)) {
            sentencia.setLong(1, idDisponibilidad);
            return sentencia.executeUpdate() == 1;
        }
    }

    private Disponibilidad mapear(ResultSet resultado) throws SQLException {
        Disponibilidad disponibilidad = new Disponibilidad();
        disponibilidad.setIdDisponibilidad(resultado.getLong("id_disponibilidad"));
        disponibilidad.setIdCancha(resultado.getInt("id_cancha"));
        disponibilidad.setFecha(resultado.getDate("fecha").toLocalDate());
        disponibilidad.setHoraInicio(resultado.getTime("hora_inicio").toLocalTime());
        disponibilidad.setHoraFin(resultado.getTime("hora_fin").toLocalTime());
        disponibilidad.setDisponible(resultado.getBoolean("disponible"));
        return disponibilidad;
    }
}
