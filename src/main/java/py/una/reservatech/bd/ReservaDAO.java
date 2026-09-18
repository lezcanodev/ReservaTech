package py.una.reservatech.bd;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

public class ReservaDAO {
    public long crear(Connection conexion, int idCancha, long idDisponibilidad,
            long idConsultaClima, String cliente) throws SQLException {
        String sql = "INSERT INTO reservas "
                + "(id_cancha, id_disponibilidad, id_consulta_clima, cliente, estado) "
                + "VALUES (?, ?, ?, ?, 'CONFIRMADA')";
        try (PreparedStatement sentencia = conexion.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            sentencia.setInt(1, idCancha);
            sentencia.setLong(2, idDisponibilidad);
            sentencia.setLong(3, idConsultaClima);
            sentencia.setString(4, cliente);
            sentencia.executeUpdate();
            try (ResultSet claves = sentencia.getGeneratedKeys()) {
                if (claves.next()) {
                    return claves.getLong(1);
                }
            }
        }
        throw new SQLException("No se pudo obtener el ID de la reserva");
    }
}

