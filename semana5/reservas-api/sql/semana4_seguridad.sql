-- =====================================================================
-- Migración de la semana 4: contraseñas y roles para los usuarios.
--
-- Una MIGRACIÓN es un script que cambia una base que ya existe, sin borrar
-- sus datos. Así evoluciona el esquema de un sistema real.
--
-- Orden para dejar la base lista para los tests (en pgAdmin, base "reservas"):
--   1. esquema.sql
--   2. datos_prueba.sql
--   3. semana4_seguridad.sql   (este archivo)
-- =====================================================================

-- Nunca se guarda la contraseña: se guarda su "hash" BCrypt (60 caracteres),
-- del que no se puede recuperar la contraseña original.
ALTER TABLE usuario ADD COLUMN IF NOT EXISTS password_hash VARCHAR(100);

ALTER TABLE usuario ADD COLUMN IF NOT EXISTS rol VARCHAR(20) NOT NULL DEFAULT 'USER'
    CHECK (rol IN ('USER', 'ADMIN'));

-- Todos los usuarios de prueba tienen la contraseña "clave123".
-- Este es su hash BCrypt (generado una vez; cada hash trae su propia "sal").
UPDATE usuario
SET password_hash = '$2a$10$05zWzMUtiQWTkX1f/4U5Se1gA3.l.tSGbSIGUMjyDYriXjxJj63ZO';

-- Ana es la administradora del recinto.
UPDATE usuario SET rol = 'ADMIN' WHERE email = 'ana@mail.cl';

SELECT id, nombre, email, rol, left(password_hash, 7) || '...' AS hash
FROM usuario ORDER BY id;
