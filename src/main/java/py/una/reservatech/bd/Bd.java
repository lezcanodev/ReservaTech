package py.una.reservatech.bd;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

import py.una.reservatech.Configuracion;

public final class Bd {
    private Bd() {
    }

    public static Connection conectar() throws SQLException {
        String host = Configuracion.valor("DB_HOST", "localhost");
        String puerto = Configuracion.valor("DB_PORT", "5432");
        String base = Configuracion.valor("RESERVATECH_DB_NAME", "reservatech");
        String usuario = Configuracion.valor("DB_USER", "postgres");
        String clave = Configuracion.valor("DB_PASSWORD", "postgres");
        String url = "jdbc:postgresql://" + host + ":" + puerto + "/" + base;
        return DriverManager.getConnection(url, usuario, clave);
    }
}

