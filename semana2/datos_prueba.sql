-- =====================================================================
-- Datos de prueba para el sistema de reservas.
-- NO MODIFICAR: si tu esquema está bien, este script carga sin errores.
-- Si falla, revisa que los nombres de tablas y columnas sean los del enunciado.
-- En pgAdmin: abre el archivo en el Query Tool y presiona F5.
-- =====================================================================

TRUNCATE pago, reserva, cancha, usuario RESTART IDENTITY CASCADE;

INSERT INTO usuario (nombre, email, telefono) VALUES
    ('Ana Rojas',      'ana@mail.cl',      '+56911111111'),   -- 1
    ('Luis Soto',      'luis@mail.cl',     '+56922222222'),   -- 2
    ('Carla Muñoz',    'carla@mail.cl',    NULL),             -- 3
    ('Diego Pérez',    'diego@mail.cl',    '+56944444444'),   -- 4
    ('Elena Castro',   'elena@mail.cl',    '+56955555555'),   -- 5
    ('Felipe Vargas',  'felipe@mail.cl',   NULL),             -- 6
    ('Gabriela Díaz',  'gabriela@mail.cl', '+56977777777');   -- 7

INSERT INTO cancha (nombre, deporte, precio_hora, activa) VALUES
    ('Fútbol 1',      'FUTBOL',     30000, true),    -- 1
    ('Fútbol 2',      'FUTBOL',     25000, true),    -- 2
    ('Tenis 1',       'TENIS',      15000, true),    -- 3
    ('Tenis 2',       'TENIS',      15000, false),   -- 4  (fuera de servicio)
    ('Pádel 1',       'PADEL',      20000, true),    -- 5
    ('Básquetbol 1',  'BASQUETBOL', 18000, true);    -- 6

INSERT INTO reserva (cancha_id, usuario_id, fecha, hora_inicio, hora_fin, estado) VALUES
    (1, 1, '2026-10-03', '10:00', '12:00', 'CONFIRMADA'),   -- 1
    (3, 2, '2026-10-05', '18:00', '19:00', 'CONFIRMADA'),   -- 2
    (5, 3, '2026-10-07', '19:00', '20:30', 'CONFIRMADA'),   -- 3
    (4, 4, '2026-10-10', '09:00', '10:00', 'CONFIRMADA'),   -- 4
    (2, 5, '2026-10-12', '20:00', '21:00', 'CANCELADA'),    -- 5
    (6, 6, '2026-10-15', '17:00', '19:00', 'CONFIRMADA'),   -- 6
    (1, 2, '2026-10-20', '21:00', '23:00', 'CONFIRMADA'),   -- 7
    (3, 1, '2026-10-25', '08:00', '09:00', 'CONFIRMADA'),   -- 8
    (1, 1, '2026-11-02', '10:00', '11:00', 'CONFIRMADA'),   -- 9
    (1, 4, '2026-11-02', '18:00', '20:00', 'CONFIRMADA'),   -- 10
    (1, 5, '2026-11-05', '19:00', '20:00', 'CONFIRMADA'),   -- 11
    (2, 2, '2026-11-05', '19:00', '20:00', 'CONFIRMADA'),   -- 12
    (3, 1, '2026-11-06', '09:00', '10:30', 'CONFIRMADA'),   -- 13
    (3, 3, '2026-11-06', '10:00', '11:00', 'CONFIRMADA'),   -- 14
    (5, 1, '2026-11-08', '20:00', '21:30', 'CONFIRMADA'),   -- 15
    (5, 6, '2026-11-09', '18:00', '19:00', 'CANCELADA'),    -- 16
    (5, 6, '2026-11-09', '19:00', '20:00', 'CONFIRMADA'),   -- 17
    (1, 3, '2026-11-12', '21:00', '22:00', 'CANCELADA'),    -- 18
    (2, 4, '2026-11-14', '11:00', '13:00', 'CONFIRMADA'),   -- 19
    (1, 1, '2026-11-15', '10:00', '12:00', 'CONFIRMADA'),   -- 20
    (5, 2, '2026-11-16', '19:00', '20:00', 'CONFIRMADA'),   -- 21
    (1, 2, '2026-12-01', '20:00', '22:00', 'CONFIRMADA'),   -- 22
    (1, 6, '2026-11-12', '21:00', '22:30', 'CONFIRMADA');   -- 23

INSERT INTO pago (reserva_id, monto, metodo) VALUES
    (1,  60000, 'DEBITO'),
    (2,  15000, 'CREDITO'),
    (3,  30000, 'DEBITO'),
    (4,  15000, 'TRANSFERENCIA'),
    (6,  36000, 'DEBITO'),
    (7,  60000, 'CREDITO'),
    (8,  15000, 'DEBITO'),
    (9,  30000, 'TRANSFERENCIA'),
    (10, 60000, 'DEBITO'),
    (11, 30000, 'CREDITO'),
    (12, 25000, 'DEBITO'),
    (13, 22500, 'DEBITO'),
    (14, 15000, 'CREDITO'),
    (15, 30000, 'TRANSFERENCIA'),
    (17, 20000, 'DEBITO'),
    (22, 60000, 'CREDITO'),
    (23, 45000, 'DEBITO');

SELECT 'usuarios' AS tabla, count(*) AS filas FROM usuario
UNION ALL SELECT 'canchas',  count(*) FROM cancha
UNION ALL SELECT 'reservas', count(*) FROM reserva
UNION ALL SELECT 'pagos',    count(*) FROM pago;
-- Esperado: usuarios 7, canchas 6, reservas 23, pagos 17
