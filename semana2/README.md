# Tarea semana 2 — Base de datos del sistema de reservas

En la semana 1 las reservas vivían en una lista de Java y se perdían al cerrar el programa. Esta semana diseñas la base de datos PostgreSQL donde vivirán de verdad: usuarios, canchas, reservas y pagos. En la semana 3, Spring Boot se conectará a estas mismas tablas.

**Plazo:** antes de la clase de la semana 3. **Tiempo estimado:** 3–4 horas (más el autoestudio).

## Antes de empezar: autoestudio (2–3 h)

Haz esto primero, en orden. Anota tus dudas para la próxima clase.

1. **SQL interactivo** — [SQLBolt](https://sqlbolt.com), lecciones 1 a 12 (SELECT, filtros, JOIN, agregaciones). Se hace en el navegador, sin instalar nada.
2. **PostgreSQL** — el [tutorial oficial](https://www.postgresql.org/docs/16/tutorial-sql.html), capítulo 2 ("The SQL Language"), secciones 2.1 a 2.9.
3. **Ejemplos de clase** — ejecuta y lee los scripts `01` a `08` de la carpeta `ejemplos` (instrucciones en su `LEEME.md`). Son una tienda en vez de canchas, pero cada técnica que necesitas para la tarea está ahí.

## Requisitos de software

- PostgreSQL 16 o superior con pgAdmin 4, el mismo que usaste para los ejemplos.
- Una base nueva llamada `reservas`: en pgAdmin, clic derecho en **Databases > Create > Database…**

## Archivos

| Archivo | Qué es | ¿Lo editas? |
| --- | --- | --- |
| `esquema.sql` | Crea las tablas. `usuario` viene hecha como modelo | **Sí** (TODO 1–3) |
| `consultas.sql` | 8 consultas, 1 índice y 1 transacción | **Sí** |
| `datos_prueba.sql` | Carga datos de ejemplo | No |
| `pruebas_restricciones.sql` | Revisa automáticamente tus restricciones | No |
| `resultados_esperados.txt` | Lo que deben devolver tus consultas | No |

## El modelo

```
usuario 1 ──── N reserva N ──── 1 cancha
                   1
                   │
                   0..1
                  pago
```

- Un usuario hace muchas reservas; una cancha recibe muchas reservas.
- Cada reserva tiene como máximo un pago (puede estar pendiente).

Los nombres exactos de columnas y sus reglas están en los comentarios de `esquema.sql`.

## Lo que tienes que hacer

1. **Diagrama entidad-relación.** Dibuja el modelo con sus columnas y cardinalidades en [dbdiagram.io](https://dbdiagram.io) o [draw.io](https://app.diagrams.net) y guárdalo como `modelo.png` en tu carpeta `semana2`.
2. **TODO 1–3 en `esquema.sql`:** crea `cancha`, `reserva` y `pago` con todas sus restricciones.
3. **Consultas C1 a C8** en `consultas.sql`.
4. **I1:** un índice para la búsqueda de reservas por cancha y fecha, con un comentario que justifique las columnas elegidas.
5. **T1:** una transacción que cree una reserva y su pago juntos, y la prueba de que si el pago falla, la reserva tampoco queda.
6. **Git:** al menos 4 commits en tu repositorio `curso-web`, carpeta `semana2` (por ejemplo: esquema, consultas C1–C4, consultas C5–C8, índice y transacción).

## Cómo comprobar tu trabajo

En pgAdmin, clic derecho en la base `reservas` > **Query Tool**. Abre cada archivo con el ícono de carpeta y presiona **F5**, en este orden:

| Paso | Archivo | Resultado esperado |
| --- | --- | --- |
| 1 | `esquema.sql` | Sin errores en la pestaña *Messages* |
| 2 | `datos_prueba.sql` | usuarios 7, canchas 6, reservas 23, pagos 17. Si da error, algún nombre de tabla o columna no coincide con el enunciado |
| 3 | `pruebas_restricciones.sql` | Las 20 filas dicen `OK`. Cada `FALLA` dice qué regla te falta (o cuál está de más) |
| 4 | `consultas.sql` | Ejecuta **una consulta a la vez** (selecciónala y F5) y compárala con `resultados_esperados.txt` |

Si cambias el esquema, repite desde el paso 1: `esquema.sql` borra las tablas y las vuelve a crear.

La transacción T1 agrega una reserva y cambia los resultados de C3 y C5. Si quieres volver a revisar las consultas después de T1, ejecuta otra vez `esquema.sql` y `datos_prueba.sql`.

## Cómo se evalúa

| Criterio | Se espera |
| --- | --- |
| Esquema | Las 20 pruebas de restricciones en `OK` |
| Consultas | Las 8 coinciden con los resultados esperados |
| Índice y transacción | Índice justificado; la transacción fallida no deja nada guardado |
| Diagrama | Entidades, columnas y cardinalidades correctas |
| Git | Al menos 4 commits con mensajes descriptivos |
| Explicación | En la próxima clase explicas en 2 minutos la diferencia entre `INNER JOIN` y `LEFT JOIN` usando tu consulta C3 |

## Desafío opcional

La consulta C8 encuentra solapes que ya ocurrieron. ¿Puede la base de datos impedir que ocurran? Investiga las restricciones `EXCLUDE` de PostgreSQL con la extensión `btree_gist` y agrega una a la tabla `reserva` que rechace reservas confirmadas que se crucen en la misma cancha y fecha.
