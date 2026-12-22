# Tarea semana 3 — La API web del sistema de reservas

En la semana 1 las reservas vivían en una lista de Java y en la semana 2 en PostgreSQL. Esta semana las une una API web hecha con Spring Boot: cualquier programa (un navegador, Postman, y en la semana 5 una página web) podrá consultar y crear reservas por HTTP.

**Plazo:** antes de la clase de la semana 4. **Tiempo estimado:** 4 horas (más el autoestudio).

## Antes de empezar: autoestudio (2–3 h)

Haz esto primero, en orden. Anota tus dudas para la próxima clase.

1. **HTTP** — [MDN: Generalidades del protocolo HTTP](https://developer.mozilla.org/es/docs/Web/HTTP/Overview) y [Códigos de estado](https://developer.mozilla.org/es/docs/Web/HTTP/Status). No hace falta memorizar los códigos: basta con 200, 201, 204, 400, 404, 409 y 500.
2. **Spring Boot** — la guía oficial [Building a RESTful Web Service](https://spring.io/guides/gs/rest-service) (unos 15 minutos).
3. **JPA** — la guía oficial [Accessing Data with JPA](https://spring.io/guides/gs/accessing-data-jpa) (unos 15 minutos).
4. **Ejemplos de clase** — ejecuta `hola-api` y `biblioteca-api` de la carpeta `ejemplos` y prueba sus `peticiones.http`. `biblioteca-api` tiene exactamente la estructura que necesitas: es la mejor referencia para esta tarea.

## Requisitos de software

- JDK 17 o superior e IntelliJ IDEA Community (los mismos de la semana 1).
- PostgreSQL con pgAdmin y la base `reservas` de la semana 2.
- Para probar la API a mano: [Postman](https://www.postman.com/downloads/), o VS Code con la extensión **REST Client**, que ejecuta el archivo `peticiones.http`.

## Preparación (15 min)

1. En pgAdmin, en la base `reservas`, ejecuta `sql/esquema.sql` y luego `sql/datos_prueba.sql`. Así la base queda exactamente como la esperan los tests. Si tu esquema de la semana 2 pasó las 20 pruebas, puedes usar el tuyo.
2. Abre `src/main/resources/application.properties` y cambia `spring.datasource.password` por tu contraseña de PostgreSQL.
3. Abre el proyecto en IntelliJ y ejecuta `ReservasApiApplication` (botón ▶). La primera vez, Maven descarga las dependencias y tarda unos minutos.
4. Abre [http://localhost:8080/usuarios](http://localhost:8080/usuarios) en el navegador: debes ver los 7 usuarios en JSON.

Si la aplicación no arranca, lee el primer error de la consola:

| Mensaje | Qué significa |
| --- | --- |
| `password authentication failed` | La contraseña de `application.properties` no es la de tu PostgreSQL |
| `database "reservas" does not exist` | Falta crear la base en pgAdmin |
| `Schema-validation: missing table [...]` | Falta ejecutar `esquema.sql` |
| `Schema-validation: missing column [x] in table [y]` | Tu `@Entity` tiene un atributo que no calza con ninguna columna: revisa el `@Column(name = ...)` |
| `Port 8080 was already in use` | La aplicación ya está corriendo en otra ventana: detenla |

## Archivos

| Archivo | Qué es | ¿Lo editas? |
| --- | --- | --- |
| `ENDPOINTS.md` | El diseño de la API | **Sí** (paso 1) |
| `modelo/`, `repositorio/`, `servicio/`, `controlador/` | El código. Todo lo de usuarios está hecho como modelo | **Sí** (archivos con TODO) |
| `dto/ReservaResponse.java` | La forma del JSON de una reserva | **Sí** (TODO 2e) |
| `dto/CanchaRequest.java`, `dto/ReservaRequest.java` | Lo que llega en el cuerpo de POST y PUT | No |
| `peticiones.http` | Peticiones para probar a mano | **Sí** (agrega las tuyas) |
| `src/test/...` | 20 tests que revisan la API | No |
| `sql/` | Esquema y datos de la semana 2 | No |

## Lo que tienes que hacer

Cada archivo con TODO explica qué escribir y qué archivo sirve de modelo.

1. **Diseño:** completa `ENDPOINTS.md` antes de programar.
2. **TODO 1, canchas:** `Cancha` (entidad), `CanchaRepository`, `CanchaService` y `CanchaController`. Usa todo lo de `Usuario` como modelo.
3. **TODO 2, reservas:** `Reserva` (entidad con dos `@ManyToOne`), `ReservaRepository`, `ReservaResponse.desde`, `ReservaService` y `ReservaController`. Usa `Libro` de `biblioteca-api` como modelo.
4. **Pruebas a mano:** completa `peticiones.http` con al menos una petición por endpoint, incluidos los errores.
5. **Git:** al menos 4 commits en `curso-web/semana3` (por ejemplo: diseño, canchas, reservas, peticiones).

Las reglas de solapamiento y la validación de datos (por ejemplo, un precio negativo) se agregan en la semana 4. Esta semana una reserva que choca con otra se acepta.

## Cómo comprobar tu trabajo

Primero vuelve a ejecutar `sql/esquema.sql` y `sql/datos_prueba.sql` en pgAdmin: si probaste a mano con `peticiones.http`, la base cambió.

Luego ejecuta los tests: en VS Code, en la pestaña **Testing** (el ícono del matraz) > **Run Tests**; en IntelliJ, clic derecho en `src/test/java` > **Run 'All Tests'**; o en la terminal, `mvn test`. Si no tienes Maven instalado, copia `mvnw`, `mvnw.cmd` y la carpeta `.mvn` desde el proyecto que generaste en clase con Spring Initializr, y usa `./mvnw test` (en Windows, `mvnw.cmd test`).

| Clase de test | Tests | Al empezar |
| --- | --- | --- |
| `UsuarioApiTest` | 5 | Pasan (si no, revisa la preparación) |
| `CanchaApiTest` | 6 | Fallan hasta terminar el TODO 1 |
| `ReservaApiTest` | 9 | Fallan hasta terminar el TODO 2 |

Los tests usan tu base `reservas`, pero cada uno deshace sus cambios al terminar (`@Transactional`): puedes ejecutarlos todas las veces que quieras.

## Cómo se evalúa

| Criterio | Se espera |
| --- | --- |
| Funciona | Los 20 tests pasan |
| Diseño | `ENDPOINTS.md` completo, con códigos correctos y la pregunta respondida |
| Código | Cada capa hace solo su trabajo: el controlador no usa repositorios, el servicio no arma respuestas HTTP salvo los errores |
| Pruebas a mano | `peticiones.http` cubre cada endpoint y sus errores |
| Git | Al menos 4 commits con mensajes descriptivos |
| Explicación | En la próxima clase explicas qué pasa, capa por capa, desde que llega `POST /reservas` hasta que la fila queda en PostgreSQL |

## Desafío opcional

Agrega `GET /usuarios/{id}/reservas`, que devuelva las reservas de un usuario (404 si el usuario no existe). Es un recurso anidado, como `GET /autores/{id}/libros` en `biblioteca-api`.
