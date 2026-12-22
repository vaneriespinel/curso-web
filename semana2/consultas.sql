-- =====================================================================
-- Tarea semana 2 - Consultas
--
-- Escribe una consulta debajo de cada enunciado.
-- En pgAdmin, ejecuta una consulta a la vez: selecciónala y presiona F5.
-- Compara tu resultado con resultados_esperados.txt.
-- Las columnas deben llamarse como se indica (usa AS para renombrar).
-- =====================================================================

-- C1. Canchas activas, ordenadas por deporte y luego por precio por hora (menor a mayor).
--     Columnas: nombre, deporte, precio_hora
SELECT nombre, deporte, precio_hora
FROM cancha
WHERE activa
ORDER BY deporte, precio_hora;




-- C2. Reservas CONFIRMADAS de la usuaria con email 'ana@mail.cl', ordenadas por fecha y hora.
--     Columnas: cancha, fecha, hora_inicio, hora_fin
--     Pista: necesitas JOIN con usuario y con cancha.
SELECT c.nombre AS cancha, r.fecha, r.hora_inicio, r.hora_fin
FROM reserva r
JOIN usuario u ON u.id = r.usuario_id
JOIN cancha  c ON c.id = r.cancha_id
WHERE u.email = 'ana@mail.cl'
  AND r.estado = 'CONFIRMADA'
ORDER BY r.fecha, r.hora_inicio;




-- C3. Cantidad de reservas CONFIRMADAS de noviembre de 2026 por cancha ACTIVA,
--     incluidas las canchas activas sin reservas (con 0).
--     Orden: más reservas primero; si empatan, por nombre de cancha.
--     Columnas: cancha, reservas
--     Pista: LEFT JOIN. Ojo: si filtras la fecha en el WHERE, pierdes las canchas con 0.
-- Los filtros de la reserva van en el ON del LEFT JOIN: así las canchas sin reservas
-- siguen apareciendo (con 0). Si fueran al WHERE, esas filas se descartarían.
SELECT c.nombre AS cancha, count(r.id) AS reservas
FROM cancha c
LEFT JOIN reserva r
       ON r.cancha_id = c.id
      AND r.estado = 'CONFIRMADA'
      AND r.fecha >= '2026-11-01' AND r.fecha < '2026-12-01'
WHERE c.activa
GROUP BY c.id, c.nombre
ORDER BY reservas DESC, c.nombre;




-- C4. Ingresos totales (suma de pagos) por deporte, de mayor a menor.
--     Columnas: deporte, ingresos
SELECT c.deporte, sum(p.monto) AS ingresos
FROM pago p
JOIN reserva r ON r.id = p.reserva_id
JOIN cancha  c ON c.id = r.cancha_id
GROUP BY c.deporte
ORDER BY ingresos DESC;




-- C5. Usuarios que nunca han hecho una reserva (en ningún estado).
--     Columnas: nombre, email
SELECT u.nombre, u.email
FROM usuario u
LEFT JOIN reserva r ON r.usuario_id = u.id
WHERE r.id IS NULL
ORDER BY u.nombre;




-- C6. Reservas CONFIRMADAS sin pago, con el monto que se debe cobrar
--     (precio_hora de la cancha × horas reservadas). Ordenadas por fecha.
--     Columnas: reserva_id, usuario, cancha, fecha, monto_pendiente
--     Pista: restar dos TIME da un intervalo. Para pasarlo a horas:
--            extract(epoch FROM (hora_fin - hora_inicio)) / 3600
--            y para dejar el monto como entero: (...)::int
SELECT r.id AS reserva_id,
       u.nombre AS usuario,
       c.nombre AS cancha,
       r.fecha,
       (c.precio_hora * extract(epoch FROM (r.hora_fin - r.hora_inicio)) / 3600)::int AS monto_pendiente
FROM reserva r
JOIN usuario u ON u.id = r.usuario_id
JOIN cancha  c ON c.id = r.cancha_id
LEFT JOIN pago p ON p.reserva_id = r.id
WHERE r.estado = 'CONFIRMADA'
  AND p.id IS NULL
ORDER BY r.fecha, r.id;




-- C7. Usuarios con 3 o más reservas CONFIRMADAS, con su total de horas reservadas.
--     Orden: más horas primero.
--     Columnas: usuario, reservas, horas
--     Pista: GROUP BY + HAVING. Para mostrar horas con un decimal: (...)::numeric(5,1)
SELECT u.nombre AS usuario,
       count(*) AS reservas,
       (sum(extract(epoch FROM (r.hora_fin - r.hora_inicio))) / 3600)::numeric(5,1) AS horas
FROM reserva r
JOIN usuario u ON u.id = r.usuario_id
WHERE r.estado = 'CONFIRMADA'
GROUP BY u.id, u.nombre
HAVING count(*) >= 3
ORDER BY horas DESC;




-- C8. Auditoría: pares de reservas CONFIRMADAS que se solapan
--     (misma cancha, mismo día y horarios cruzados). Cada par una sola vez.
--     Columnas: reserva_a, reserva_b, cancha, fecha
--     Pista: une la tabla reserva consigo misma (reserva a JOIN reserva b).
--            Es la misma regla de seSolapaCon de la semana 1.
--            a.id < b.id evita comparar una reserva consigo misma y repetir el par.
SELECT a.id AS reserva_a, b.id AS reserva_b, c.nombre AS cancha, a.fecha
FROM reserva a
JOIN reserva b
  ON b.cancha_id = a.cancha_id
 AND b.fecha = a.fecha
 AND a.id < b.id
 AND a.hora_inicio < b.hora_fin      -- misma regla que seSolapaCon (semana 1):
 AND b.hora_inicio < a.hora_fin      -- los rangos se cruzan si cada uno empieza antes de que termine el otro
JOIN cancha c ON c.id = a.cancha_id
WHERE a.estado = 'CONFIRMADA'
  AND b.estado = 'CONFIRMADA'
ORDER BY a.id, b.id;




-- =====================================================================
-- I1. Índice
-- Cada vez que alguien intenta reservar, el sistema busca las reservas
-- de esa cancha en esa fecha para revisar si hay solape.
-- Crea un índice que acelere esa búsqueda y explica en un comentario por qué
-- elegiste esas columnas. Luego ejecuta EXPLAIN de la búsqueda.
-- =====================================================================

-- Columnas (cancha_id, fecha): la búsqueda de solapes SIEMPRE filtra por cancha y por
-- fecha con igualdad. Juntas son muy selectivas (pocas reservas por cancha por día), así
-- que PostgreSQL encuentra esas filas sin recorrer toda la tabla.
-- Va cancha_id primero porque también sirve para buscar solo por cancha (por ejemplo,
-- GET /reservas?canchaId=3 de la semana 3). El orden de un índice compuesto importa:
-- sirve para filtrar por la primera columna sola, pero no por la segunda sola.
CREATE INDEX IF NOT EXISTS idx_reserva_cancha_fecha ON reserva (cancha_id, fecha);

-- Con pocas filas PostgreSQL puede preferir leer la tabla completa (Seq Scan) porque es
-- más barato; con miles de reservas usará el índice. Para ver el plan con el índice:
--   SET enable_seqscan = off;  (y luego RESET enable_seqscan;)
EXPLAIN
SELECT * FROM reserva
WHERE cancha_id = 1 AND fecha = '2026-11-02';




-- =====================================================================
-- T1. Transacción
-- Escribe una transacción que cree una reserva de Gabriela (usuario 7) en
-- Básquetbol 1 (cancha 6) el 2026-11-21 de 18:00 a 19:00, y su pago de
-- $18.000 con DEBITO, de modo que se guarden las dos cosas o ninguna.
-- Pista: currval('reserva_id_seq') entrega el id que acabas de insertar.
--
-- Después, copia la transacción para el 2026-11-22 usando el método 'BITCOIN'
-- y comprueba con un SELECT que esa segunda reserva NO quedó guardada.
-- En pgAdmin la ejecución se detiene en el error: luego ejecuta ROLLBACK; por separado.
-- =====================================================================

-- Transacción exitosa: se guardan la reserva y su pago, o ninguno.
BEGIN;
INSERT INTO reserva (cancha_id, usuario_id, fecha, hora_inicio, hora_fin)
VALUES (6, 7, '2026-11-21', '18:00', '19:00');
INSERT INTO pago (reserva_id, monto, metodo)
VALUES (currval('reserva_id_seq'), 18000, 'DEBITO');
COMMIT;

-- Transacción fallida: 'BITCOIN' no es un método válido (CHECK), el segundo INSERT falla
-- y la transacción completa queda abortada.
BEGIN;
INSERT INTO reserva (cancha_id, usuario_id, fecha, hora_inicio, hora_fin)
VALUES (6, 7, '2026-11-22', '18:00', '19:00');
INSERT INTO pago (reserva_id, monto, metodo)
VALUES (currval('reserva_id_seq'), 18000, 'BITCOIN');
COMMIT;
-- En pgAdmin la ejecución se detiene en el error de arriba. Ejecuta por separado:
ROLLBACK;

-- Comprobación: la reserva del 21 quedó (con su pago) y la del 22 NO.
SELECT r.id, r.fecha, r.hora_inicio, p.monto, p.metodo
FROM reserva r
LEFT JOIN pago p ON p.reserva_id = r.id
WHERE r.usuario_id = 7 AND r.fecha IN ('2026-11-21', '2026-11-22')
ORDER BY r.fecha;
-- Resultado esperado: una sola fila (2026-11-21, 18000, DEBITO).
