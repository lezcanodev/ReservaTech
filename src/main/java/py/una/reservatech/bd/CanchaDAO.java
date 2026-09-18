package py.una.reservatech.bd;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import py.una.reservatech.entidad.Cancha;

public class CanchaDAO {
    public Cancha buscarPorId(int idCancha) throws SQLException {
        String sql = "SELECT id_cancha, nombre, ubicacion, id_estacion_clima, latitud, longitud, activa "
                + "FROM canchas WHERE id_cancha = ?";
        try (Connection conexion = Bd.conectar(); PreparedStatement sentencia = conexion.prepareStatement(sql)) {
            sentencia.setInt(1, idCancha);
            try (ResultSet resultado = sentencia.executeQuery()) {
                return resultado.next() ? mapear(resultado) : null;
            }
        }
    }

    public List<Cancha> listarActivas() throws SQLException {
        String sql = "SELECT id_cancha, nombre, ubicacion, id_estacion_clima, latitud, longitud, activa "
                + "FROM canchas WHERE activa = TRUE ORDER BY id_cancha";
        List<Cancha> canchas = new ArrayList<Cancha>();
        try (Connection conexion = Bd.conectar();
                PreparedStatement sentencia = conexion.prepareStatement(sql);
                ResultSet resultado = sentencia.executeQuery()) {
            while (resultado.next()) {
                canchas.add(mapear(resultado));
            }
        }
        return canchas;
    }

    private Cancha mapear(ResultSet resultado) throws SQLException {
        Cancha cancha = new Cancha();
        cancha.setIdCancha(resultado.getInt("id_cancha"));
        cancha.setNombre(resultado.getString("nombre"));
        cancha.setUbicacion(resultado.getString("ubicacion"));
        cancha.setIdEstacionClima(resultado.getString("id_estacion_clima"));
        cancha.setLatitud(resultado.getDouble("latitud"));
        cancha.setLongitud(resultado.getDouble("longitud"));
        cancha.setActiva(resultado.getBoolean("activa"));
        return cancha;
    }
}

