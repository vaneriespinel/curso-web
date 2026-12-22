-- =====================================================================
-- Tarea semana 2 - Esquema del sistema de reservas de canchas
--
-- Completa las tablas marcadas con TODO.
-- Los nombres de tablas y columnas deben ser EXACTAMENTE los indicados,
-- porque datos_prueba.sql y pruebas_restricciones.sql los usan.
-- Mira 01_crear_tablas.sql de los ejemplos si necesitas recordar la sintaxis.
-- =====================================================================

DROP TABLE IF EXISTS pago, reserva, cancha, usuario CASCADE;

-- Tabla de ejemplo, ya resuelta: úsala como modelo para las demás.
CREATE TABLE usuario (
    id          SERIAL PRIMARY KEY,
    nombre      VARCHAR(100) NOT NULL,
    email       VARCHAR(120) NOT NULL UNIQUE,
    telefono    VARCHAR(20),
    creado_en   TIMESTAMP NOT NULL DEFAULT now()
);

-- TODO 1: tabla cancha
--   id           identificador autoincremental (clave primaria)
--   nombre       texto de hasta 50 caracteres, obligatorio, no se puede repetir
--   deporte      texto de hasta 20, obligatorio; solo 'FUTBOL', 'TENIS', 'PADEL' o 'BASQUETBOL'
--   precio_hora  entero, obligatorio, mayor que 0
--   activa       booleano, obligatorio, por defecto true
CREATE TABLE cancha (
    id           SERIAL PRIMARY KEY,
    nombre       VARCHAR(50) NOT NULL UNIQUE,
    deporte      VARCHAR(20) NOT NULL
                 CHECK (deporte IN ('FUTBOL', 'TENIS', 'PADEL', 'BASQUETBOL')),
    precio_hora  INTEGER NOT NULL CHECK (precio_hora > 0),
    activa       BOOLEAN NOT NULL DEFAULT true
);


-- TODO 2: tabla reserva
--   id           identificador autoincremental (clave primaria)
--   cancha_id    obligatorio, debe existir en cancha
--   usuario_id   obligatorio, debe existir en usuario
--   fecha        fecha, obligatoria
--   hora_inicio  hora (tipo TIME), obligatoria
--   hora_fin     hora (tipo TIME), obligatoria
--   estado       texto de hasta 20, obligatorio, por defecto 'CONFIRMADA';
--                solo 'CONFIRMADA' o 'CANCELADA'
--   creada_en    fecha y hora, obligatoria, por defecto now()
-- Reglas de la tabla completa:
--   - hora_fin debe ser posterior a hora_inicio
--   - el recinto abre a las 08:00 y cierra a las 23:00
--     (ninguna reserva empieza antes de las 08:00 ni termina después de las 23:00)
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
    CONSTRAINT reserva_horario_valido CHECK (hora_fin > hora_inicio),
    CONSTRAINT reserva_dentro_de_horario CHECK (hora_inicio >= '08:00' AND hora_fin <= '23:00')
);


-- TODO 3: tabla pago  (cada reserva tiene como máximo UN pago)
--   id           identificador autoincremental (clave primaria)
--   reserva_id   obligatorio, debe existir en reserva, no se puede repetir
--   monto        entero, obligatorio, mayor que 0
--   metodo       texto de hasta 20, obligatorio; solo 'DEBITO', 'CREDITO' o 'TRANSFERENCIA'
--   pagado_en    fecha y hora, obligatoria, por defecto now()
CREATE TABLE pago (
    id          SERIAL PRIMARY KEY,
    reserva_id  INTEGER NOT NULL UNIQUE REFERENCES reserva(id),  -- UNIQUE: máximo un pago por reserva
    monto       INTEGER NOT NULL CHECK (monto > 0),
    metodo      VARCHAR(20) NOT NULL
                CHECK (metodo IN ('DEBITO', 'CREDITO', 'TRANSFERENCIA')),
    pagado_en   TIMESTAMP NOT NULL DEFAULT now()
);
