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



-- C2. Reservas CONFIRMADAS de la usuaria con email 'ana@mail.cl', ordenadas por fecha y hora.
--     Columnas: cancha, fecha, hora_inicio, hora_fin
--     Pista: necesitas JOIN con usuario y con cancha.



-- C3. Cantidad de reservas CONFIRMADAS de noviembre de 2026 por cancha ACTIVA,
--     incluidas las canchas activas sin reservas (con 0).
--     Orden: más reservas primero; si empatan, por nombre de cancha.
--     Columnas: cancha, reservas
--     Pista: LEFT JOIN. Ojo: si filtras la fecha en el WHERE, pierdes las canchas con 0.



-- C4. Ingresos totales (suma de pagos) por deporte, de mayor a menor.
--     Columnas: deporte, ingresos



-- C5. Usuarios que nunca han hecho una reserva (en ningún estado).
--     Columnas: nombre, email



-- C6. Reservas CONFIRMADAS sin pago, con el monto que se debe cobrar
--     (precio_hora de la cancha × horas reservadas). Ordenadas por fecha.
--     Columnas: reserva_id, usuario, cancha, fecha, monto_pendiente
--     Pista: restar dos TIME da un intervalo. Para pasarlo a horas:
--            extract(epoch FROM (hora_fin - hora_inicio)) / 3600
--            y para dejar el monto como entero: (...)::int



-- C7. Usuarios con 3 o más reservas CONFIRMADAS, con su total de horas reservadas.
--     Orden: más horas primero.
--     Columnas: usuario, reservas, horas
--     Pista: GROUP BY + HAVING. Para mostrar horas con un decimal: (...)::numeric(5,1)



-- C8. Auditoría: pares de reservas CONFIRMADAS que se solapan
--     (misma cancha, mismo día y horarios cruzados). Cada par una sola vez.
--     Columnas: reserva_a, reserva_b, cancha, fecha
--     Pista: une la tabla reserva consigo misma (reserva a JOIN reserva b).
--            Es la misma regla de seSolapaCon de la semana 1.
--            a.id < b.id evita comparar una reserva consigo misma y repetir el par.



-- =====================================================================
-- I1. Índice
-- Cada vez que alguien intenta reservar, el sistema busca las reservas
-- de esa cancha en esa fecha para revisar si hay solape.
-- Crea un índice que acelere esa búsqueda y explica en un comentario por qué
-- elegiste esas columnas. Luego ejecuta EXPLAIN de la búsqueda.
-- =====================================================================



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


