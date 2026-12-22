-- =====================================================================
-- Esquema de la semana 2 (si el tuyo pasó las 20 pruebas, también sirve)
-- =====================================================================

DROP TABLE IF EXISTS pago, reserva, cancha, usuario CASCADE;

CREATE TABLE usuario (
    id          SERIAL PRIMARY KEY,
    nombre      VARCHAR(100) NOT NULL,
    email       VARCHAR(120) NOT NULL UNIQUE,
    telefono    VARCHAR(20),
    creado_en   TIMESTAMP NOT NULL DEFAULT now()
);

CREATE TABLE cancha (
    id           SERIAL PRIMARY KEY,
    nombre       VARCHAR(50) NOT NULL UNIQUE,
    deporte      VARCHAR(20) NOT NULL
                 CHECK (deporte IN ('FUTBOL', 'TENIS', 'PADEL', 'BASQUETBOL')),
    precio_hora  INTEGER NOT NULL CHECK (precio_hora > 0),
    activa       BOOLEAN NOT NULL DEFAULT true
);

CREATE TABLE reserva (
    id           SERIAL PRIMARY KEY,
    cancha_id    INTEGER NOT NULL REFERENCES cancha(id),
    usuario_id   INTEGER NOT NULL REFERENCES usuario(id),
    fecha        DATE NOT NULL,
    hora_inicio  TIME NOT NULL,
    hora_fin     TIME NOT NULL,
    estado       VARCHAR(20) NOT NULL DEFAULT 'CONFIRMADA'
                 CHECK (estado IN ('CONFIRMADA', 'CANCELADA')),
    creada_en    TIMESTAMP NOT NULL DEFAULT now(),
    CHECK (hora_fin > hora_inicio),
    CHECK (hora_inicio >= '08:00' AND hora_fin <= '23:00')
);

-- Relación 1:1 con reserva: UNIQUE en la clave foránea impide dos pagos para la misma reserva
CREATE TABLE pago (
    id          SERIAL PRIMARY KEY,
    reserva_id  INTEGER NOT NULL UNIQUE REFERENCES reserva(id),
    monto       INTEGER NOT NULL CHECK (monto > 0),
    metodo      VARCHAR(20) NOT NULL
                CHECK (metodo IN ('DEBITO', 'CREDITO', 'TRANSFERENCIA')),
    pagado_en   TIMESTAMP NOT NULL DEFAULT now()
);
