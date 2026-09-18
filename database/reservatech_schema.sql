CREATE TABLE IF NOT EXISTS canchas (
    id_cancha SERIAL PRIMARY KEY,
    nombre VARCHAR(100) NOT NULL,
    ubicacion VARCHAR(150) NOT NULL,
    id_estacion_clima VARCHAR(20) NOT NULL,
    latitud DOUBLE PRECISION NOT NULL,
    longitud DOUBLE PRECISION NOT NULL,
    activa BOOLEAN NOT NULL DEFAULT TRUE
);

CREATE TABLE IF NOT EXISTS disponibilidades (
    id_disponibilidad BIGSERIAL PRIMARY KEY,
    id_cancha INTEGER NOT NULL REFERENCES canchas(id_cancha) ON DELETE CASCADE,
    fecha DATE NOT NULL,
    hora_inicio TIME NOT NULL,
    hora_fin TIME NOT NULL,
    disponible BOOLEAN NOT NULL DEFAULT TRUE,
    CONSTRAINT chk_horas CHECK (hora_fin > hora_inicio),
    CONSTRAINT uq_disponibilidad UNIQUE (id_cancha, fecha, hora_inicio, hora_fin)
);

CREATE TABLE IF NOT EXISTS consultas_clima (
    id_consulta BIGSERIAL PRIMARY KEY,
    id_cancha INTEGER NOT NULL REFERENCES canchas(id_cancha),
    id_estacion_clima VARCHAR(20) NOT NULL,
    fecha_alquiler DATE NOT NULL,
    hora_inicio TIME NOT NULL,
    hora_fin TIME NOT NULL,
    fecha_consulta TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    temperatura DOUBLE PRECISION NOT NULL,
    sensacion_termica DOUBLE PRECISION NOT NULL,
    condicion VARCHAR(100) NOT NULL,
    probabilidad_lluvia INTEGER NOT NULL CHECK (probabilidad_lluvia BETWEEN 0 AND 100),
    clima_adecuado BOOLEAN NOT NULL,
    motivo VARCHAR(255) NOT NULL
);

CREATE TABLE IF NOT EXISTS reservas (
    id_reserva BIGSERIAL PRIMARY KEY,
    id_cancha INTEGER NOT NULL REFERENCES canchas(id_cancha),
    id_disponibilidad BIGINT NOT NULL REFERENCES disponibilidades(id_disponibilidad),
    id_consulta_clima BIGINT NOT NULL REFERENCES consultas_clima(id_consulta),
    cliente VARCHAR(150) NOT NULL,
    fecha_reserva TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    estado VARCHAR(30) NOT NULL DEFAULT 'CONFIRMADA',
    CONSTRAINT uq_reserva_disponibilidad UNIQUE (id_disponibilidad)
);

CREATE INDEX IF NOT EXISTS idx_disponibilidad_busqueda
    ON disponibilidades (id_cancha, fecha, hora_inicio, hora_fin);

