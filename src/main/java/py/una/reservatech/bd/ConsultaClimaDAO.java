package py.una.reservatech.bd;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Time;
import java.time.LocalDate;
import java.time.LocalTime;

import py.una.reservatech.entidad.Cancha;
import py.una.reservatech.entidad.Clima;

public class ConsultaClimaDAO {
    public long guardar(Cancha cancha, LocalDate fecha, LocalTime inicio, LocalTime fin,
            Clima clima, boolean adecuado, String motivo) throws SQLException {
        String sql = "INSERT INTO consultas_clima (id_cancha, id_estacion_clima, fecha_alquiler, "
                + "hora_inicio, hora_fin, temperatura, sensacion_termica, condicion, "
                + "probabilidad_lluvia, clima_adecuado, motivo) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection conexion = Bd.conectar();
                PreparedStatement sentencia = conexion.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            sentencia.setInt(1, cancha.getIdCancha());
            // Referencia configurada en la cancha, no identificador devuelto por ClimaTech.
            sentencia.setString(2, cancha.getIdEstacionClima());
            sentencia.setDate(3, Date.valueOf(fecha));
            sentencia.setTime(4, Time.valueOf(inicio));
            sentencia.setTime(5, Time.valueOf(fin));
            sentencia.setDouble(6, clima.getTemperatura());
            sentencia.setDouble(7, clima.getSensacionTermica());
            sentencia.setString(8, clima.getCondicion());
            sentencia.setInt(9, clima.getProbabilidadLluvia());
            sentencia.setBoolean(10, adecuado);
            sentencia.setString(11, motivo);
            sentencia.executeUpdate();
            try (ResultSet claves = sentencia.getGeneratedKeys()) {
                if (claves.next()) {
                    return claves.getLong(1);
                }
            }
        }
        throw new SQLException("No se pudo obtener el ID de la consulta climatica");
    }
}
