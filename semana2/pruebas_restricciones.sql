-- =====================================================================
-- Pruebas automáticas de tu esquema. NO MODIFICAR.
--
-- Cada prueba intenta un INSERT o DELETE y luego lo deshace, así que
-- no cambia tus datos. Ejecutar DESPUÉS de datos_prueba.sql.
-- En pgAdmin: abre el archivo en el Query Tool y presiona F5.
--
-- Resultado esperado: todas las filas dicen "OK".
-- Una fila con "FALLA" indica qué restricción falta o sobra.
-- =====================================================================

-- Función auxiliar: ejecuta la sentencia y revisa si fue rechazada o aceptada.
-- El bloque EXCEPTION deshace siempre la sentencia, pase lo que pase.
CREATE OR REPLACE FUNCTION pg_temp.probar(sentencia TEXT, debe_fallar BOOLEAN)
RETURNS TEXT AS $$
BEGIN
    BEGIN
        EXECUTE sentencia;
        RAISE SQLSTATE 'P0099';            -- se ejecutó: forzamos la vuelta atrás
    EXCEPTION
        WHEN SQLSTATE 'P0099' THEN
            IF debe_fallar THEN RETURN 'FALLA: se aceptó y debía rechazarse'; END IF;
            RETURN 'OK: aceptada';
        WHEN OTHERS THEN
            IF debe_fallar THEN RETURN 'OK: rechazada'; END IF;
            RETURN 'FALLA: se rechazó y debía aceptarse (' || SQLERRM || ')';
    END;
END;
$$ LANGUAGE plpgsql;

SELECT n AS "#", prueba, pg_temp.probar(sentencia, debe_fallar) AS resultado
FROM (VALUES
    -- ---------- Cosas que DEBEN rechazarse ----------
    (1,  'Usuario sin email',
         $q$INSERT INTO usuario (nombre) VALUES ('Sin Email')$q$, true),
    (2,  'Email repetido',
         $q$INSERT INTO usuario (nombre, email) VALUES ('Otra Ana', 'ana@mail.cl')$q$, true),
    (3,  'Cancha con precio 0',
         $q$INSERT INTO cancha (nombre, deporte, precio_hora) VALUES ('Gratis', 'FUTBOL', 0)$q$, true),
    (4,  'Cancha de un deporte no permitido',
         $q$INSERT INTO cancha (nombre, deporte, precio_hora) VALUES ('Hielo', 'CURLING', 10000)$q$, true),
    (5,  'Nombre de cancha repetido',
         $q$INSERT INTO cancha (nombre, deporte, precio_hora) VALUES ('Fútbol 1', 'FUTBOL', 10000)$q$, true),
    (6,  'Reserva en una cancha que no existe',
         $q$INSERT INTO reserva (cancha_id, usuario_id, fecha, hora_inicio, hora_fin) VALUES (999, 1, '2026-11-20', '10:00', '11:00')$q$, true),
    (7,  'Reserva de un usuario que no existe',
         $q$INSERT INTO reserva (cancha_id, usuario_id, fecha, hora_inicio, hora_fin) VALUES (1, 999, '2026-11-20', '10:00', '11:00')$q$, true),
    (8,  'Reserva que termina antes de empezar',
         $q$INSERT INTO reserva (cancha_id, usuario_id, fecha, hora_inicio, hora_fin) VALUES (1, 1, '2026-11-20', '12:00', '11:00')$q$, true),
    (9,  'Reserva antes de las 08:00',
         $q$INSERT INTO reserva (cancha_id, usuario_id, fecha, hora_inicio, hora_fin) VALUES (1, 1, '2026-11-20', '07:00', '08:00')$q$, true),
    (10, 'Reserva después de las 23:00',
         $q$INSERT INTO reserva (cancha_id, usuario_id, fecha, hora_inicio, hora_fin) VALUES (1, 1, '2026-11-20', '22:30', '23:30')$q$, true),
    (11, 'Reserva con estado inválido',
         $q$INSERT INTO reserva (cancha_id, usuario_id, fecha, hora_inicio, hora_fin, estado) VALUES (1, 1, '2026-11-20', '10:00', '11:00', 'PENDIENTE')$q$, true),
    (12, 'Segundo pago para la misma reserva',
         $q$INSERT INTO pago (reserva_id, monto, metodo) VALUES (1, 60000, 'DEBITO')$q$, true),
    (13, 'Pago con monto negativo',
         $q$INSERT INTO pago (reserva_id, monto, metodo) VALUES (19, -5000, 'DEBITO')$q$, true),
    (14, 'Pago con método inválido',
         $q$INSERT INTO pago (reserva_id, monto, metodo) VALUES (19, 50000, 'BITCOIN')$q$, true),
    (15, 'Borrar un usuario que tiene reservas',
         $q$DELETE FROM usuario WHERE id = 1$q$, true),
    -- ---------- Cosas que DEBEN aceptarse (para no restringir de más) ----------
    (16, 'Usuario sin teléfono',
         $q$INSERT INTO usuario (nombre, email) VALUES ('Sin Teléfono', 'nuevo@mail.cl')$q$, false),
    (17, 'Reserva de 22:00 a 23:00 (último horario)',
         $q$INSERT INTO reserva (cancha_id, usuario_id, fecha, hora_inicio, hora_fin) VALUES (1, 1, '2026-11-20', '22:00', '23:00')$q$, false),
    (18, 'Reserva sin estado queda CONFIRMADA',
         $q$DO $d$ DECLARE e TEXT; BEGIN
              INSERT INTO reserva (cancha_id, usuario_id, fecha, hora_inicio, hora_fin)
              VALUES (3, 2, '2026-11-20', '08:00', '09:00') RETURNING estado INTO e;
              IF e IS DISTINCT FROM 'CONFIRMADA' THEN RAISE EXCEPTION 'el estado por defecto es %', e; END IF;
            END $d$$q$, false),
    (19, 'Pago de una reserva que aún no tiene pago',
         $q$INSERT INTO pago (reserva_id, monto, metodo) VALUES (19, 50000, 'TRANSFERENCIA')$q$, false),
    (20, 'Borrar un usuario sin reservas',
         $q$DELETE FROM usuario WHERE id = 7$q$, false)
) AS t(n, prueba, sentencia, debe_fallar)
ORDER BY n;
