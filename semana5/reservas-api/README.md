# reservas-api: punto de partida de la tarea 5

Es la solución de la semana 4 (25 tests). Lo único que falta es CORS: sigue la **Parte 1** de `../README.md`.

1. Copia `semana5/ejemplos/biblioteca-api/src/main/java/cl/curso/biblioteca/seguridad/CorsConfig.java`
   a `src/main/java/cl/curso/reservas/seguridad/` y cambia la primera línea a `package cl.curso.reservas.seguridad;`
2. En `SeguridadConfig.java` busca el comentario `TODO semana 5` y agrega `.cors(Customizer.withDefaults())`
   (import `org.springframework.security.config.Customizer`).
3. `mvn test`: 25 tests en verde.

Base de datos: base `reservas` en pgAdmin con `sql/esquema.sql`, `sql/datos_prueba.sql` y `sql/semana4_seguridad.sql`, en ese orden.
