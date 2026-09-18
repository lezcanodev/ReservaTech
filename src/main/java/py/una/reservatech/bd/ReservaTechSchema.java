package py.una.reservatech.bd;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Time;
import java.time.LocalDate;
import java.time.LocalTime;

public final class ReservaTechSchema {
    private ReservaTechSchema() {
    }

    public static void inicializar() throws SQLException {
        try (Connection conexion = Bd.conectar(); Statement sentencia = conexion.createStatement()) {
            sentencia.execute("CREATE TABLE IF NOT EXISTS canchas ("
                    + "id_cancha SERIAL PRIMARY KEY, "
                    + "nombre VARCHAR(100) NOT NULL, "
                    + "ubicacion VARCHAR(150) NOT NULL, "
                    + "id_estacion_clima VARCHAR(20) NOT NULL, "
                    + "latitud DOUBLE PRECISION NOT NULL, "
                    + "longitud DOUBLE PRECISION NOT NULL, "
                    + "activa BOOLEAN NOT NULL DEFAULT TRUE)");

            sentencia.execute("CREATE TABLE IF NOT EXISTS disponibilidades ("
                    + "id_disponibilidad BIGSERIAL PRIMARY KEY, "
                    + "id_cancha INTEGER NOT NULL REFERENCES canchas(id_cancha) ON DELETE CASCADE, "
                    + "fecha DATE NOT NULL, hora_inicio TIME NOT NULL, hora_fin TIME NOT NULL, "
                    + "disponible BOOLEAN NOT NULL DEFAULT TRUE, "
                    + "CONSTRAINT chk_horas CHECK (hora_fin > hora_inicio), "
                    + "CONSTRAINT uq_disponibilidad UNIQUE (id_cancha, fecha, hora_inicio, hora_fin))");

            sentencia.execute("CREATE TABLE IF NOT EXISTS consultas_clima ("
                    + "id_consulta BIGSERIAL PRIMARY KEY, "
                    + "id_cancha INTEGER NOT NULL REFERENCES canchas(id_cancha), "
                    + "id_estacion_clima VARCHAR(20) NOT NULL, "
                    + "fecha_alquiler DATE NOT NULL, hora_inicio TIME NOT NULL, hora_fin TIME NOT NULL, "
                    + "fecha_consulta TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP, "
                    + "temperatura DOUBLE PRECISION NOT NULL, sensacion_termica DOUBLE PRECISION NOT NULL, "
                    + "condicion VARCHAR(100) NOT NULL, probabilidad_lluvia INTEGER NOT NULL "
                    + "CHECK (probabilidad_lluvia BETWEEN 0 AND 100), "
                    + "clima_adecuado BOOLEAN NOT NULL, motivo VARCHAR(255) NOT NULL)");

            sentencia.execute("CREATE TABLE IF NOT EXISTS reservas ("
                    + "id_reserva BIGSERIAL PRIMARY KEY, "
                    + "id_cancha INTEGER NOT NULL REFERENCES canchas(id_cancha), "
                    + "id_disponibilidad BIGINT NOT NULL REFERENCES disponibilidades(id_disponibilidad), "
                    + "id_consulta_clima BIGINT NOT NULL REFERENCES consultas_clima(id_consulta), "
                    + "cliente VARCHAR(150) NOT NULL, "
                    + "fecha_reserva TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP, "
                    + "estado VARCHAR(30) NOT NULL DEFAULT 'CONFIRMADA', "
                    + "CONSTRAINT uq_reserva_disponibilidad UNIQUE (id_disponibilidad))");

            sentencia.execute("CREATE INDEX IF NOT EXISTS idx_disponibilidad_busqueda "
                    + "ON disponibilidades (id_cancha, fecha, hora_inicio, hora_fin)");
        }
        cargarDatosIniciales();
    }

    private static void cargarDatosIniciales() throws SQLException {
        Object[][] canchas = {
                { 1, "Cancha Central", "Asuncion", "EST-001", -25.2637, -57.5759 },
                { 2, "Cancha Lambare", "Lambare", "EST-002", -25.3500, -57.6300 },
                { 3, "Cancha San Lorenzo", "San Lorenzo", "EST-003", -25.2900, -57.5100 }
        };

        try (Connection conexion = Bd.conectar()) {
            String sqlCancha = "INSERT INTO canchas "
                    + "(id_cancha, nombre, ubicacion, id_estacion_clima, latitud, longitud, activa) "
                    + "VALUES (?, ?, ?, ?, ?, ?, TRUE) ON CONFLICT (id_cancha) DO UPDATE SET "
                    + "nombre = EXCLUDED.nombre, ubicacion = EXCLUDED.ubicacion, "
                    + "id_estacion_clima = EXCLUDED.id_estacion_clima, latitud = EXCLUDED.latitud, "
                    + "longitud = EXCLUDED.longitud";
            try (PreparedStatement sentencia = conexion.prepareStatement(sqlCancha)) {
                for (Object[] cancha : canchas) {
                    sentencia.setInt(1, (Integer) cancha[0]);
                    sentencia.setString(2, (String) cancha[1]);
                    sentencia.setString(3, (String) cancha[2]);
                    sentencia.setString(4, (String) cancha[3]);
                    sentencia.setDouble(5, (Double) cancha[4]);
                    sentencia.setDouble(6, (Double) cancha[5]);
                    sentencia.addBatch();
                }
                sentencia.executeBatch();
            }

            String sqlDisponibilidad = "INSERT INTO disponibilidades "
                    + "(id_cancha, fecha, hora_inicio, hora_fin, disponible) VALUES (?, ?, ?, ?, TRUE) "
                    + "ON CONFLICT (id_cancha, fecha, hora_inicio, hora_fin) DO NOTHING";
            LocalTime[][] horarios = {
                    { LocalTime.of(18, 0), LocalTime.of(19, 0) },
                    { LocalTime.of(19, 0), LocalTime.of(20, 0) },
                    { LocalTime.of(20, 0), LocalTime.of(21, 0) }
            };
            try (PreparedStatement sentencia = conexion.prepareStatement(sqlDisponibilidad)) {
                for (int dia = 0; dia < 7; dia++) {
                    LocalDate fecha = LocalDate.now().plusDays(dia);
                    for (Object[] cancha : canchas) {
                        for (LocalTime[] horario : horarios) {
                            sentencia.setInt(1, (Integer) cancha[0]);
                            sentencia.setDate(2, Date.valueOf(fecha));
                            sentencia.setTime(3, Time.valueOf(horario[0]));
                            sentencia.setTime(4, Time.valueOf(horario[1]));
                            sentencia.addBatch();
                        }
                    }
                }
                sentencia.executeBatch();
            }

            try (Statement sentencia = conexion.createStatement()) {
                sentencia.execute("SELECT setval(pg_get_serial_sequence('canchas', 'id_cancha'), "
                        + "COALESCE((SELECT MAX(id_cancha) FROM canchas), 1), true)");
            }
        }
    }
}

