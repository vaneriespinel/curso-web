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
    telefono    VARCHAR(20),                       -- opcional
    creado_en   TIMESTAMP NOT NULL DEFAULT now()
);

-- TODO 1: tabla cancha
--   id           identificador autoincremental (clave primaria)
--   nombre       texto de hasta 50 caracteres, obligatorio, no se puede repetir
--   deporte      texto de hasta 20, obligatorio; solo 'FUTBOL', 'TENIS', 'PADEL' o 'BASQUETBOL'
--   precio_hora  entero, obligatorio, mayor que 0
--   activa       booleano, obligatorio, por defecto true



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



-- TODO 3: tabla pago  (cada reserva tiene como máximo UN pago)
--   id           identificador autoincremental (clave primaria)
--   reserva_id   obligatorio, debe existir en reserva, no se puede repetir
--   monto        entero, obligatorio, mayor que 0
--   metodo       texto de hasta 20, obligatorio; solo 'DEBITO', 'CREDITO' o 'TRANSFERENCIA'
--   pagado_en    fecha y hora, obligatoria, por defecto now()


