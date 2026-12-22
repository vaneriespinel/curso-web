# Tarea semana 4 — Una API segura y que no acepta datos malos

La API de la semana 3 funciona, pero confía en todo: acepta una cancha con precio negativo, deja reservar un horario ocupado y cualquiera puede crear canchas. Esta semana la API aprende a decir que no, con el código HTTP correcto y un mensaje claro:

- **400** si los datos son inválidos, con el detalle de cada campo.
- **409** si una reserva choca con otra.
- **401** si no hay login.
- **403** si el usuario no tiene permiso.

**Plazo:** antes de la clase de la semana 5. **Tiempo estimado:** 4 horas (más el autoestudio).

## Antes de empezar: autoestudio (2–3 h)

1. **JWT** — [Introducción a JSON Web Tokens](https://jwt.io/introduction) (15 min). Después pega un token de tu API en [jwt.io](https://jwt.io) y mira lo que trae adentro.
2. **Validación** — [Validation en la documentación de Spring Boot](https://docs.spring.io/spring-boot/reference/io/validation.html) y la lista de anotaciones de [Jakarta Bean Validation](https://jakarta.ee/specifications/bean-validation/3.0/apidocs/jakarta/validation/constraints/package-summary) (20 min).
3. **Errores** — [Error Responses en Spring](https://docs.spring.io/spring-framework/reference/web/webmvc/mvc-ann-rest-exceptions.html): qué es `ProblemDetail` (15 min).
4. **Seguridad** — [Resource Server con JWT en Spring Security](https://docs.spring.io/spring-security/reference/servlet/oauth2/resource-server/jwt.html), solo las secciones "Minimal Configuration" y "How JWT Authentication Works" (30 min).
5. **Ejemplo de clase** — `biblioteca-api` de esta semana: ejecútalo y prueba su `peticiones.http`. Tiene validación, errores, un 409 y seguridad, y es la mejor referencia para esta tarea.

## Preparación (15 min)

1. En pgAdmin, base `reservas`, ejecuta en orden:
    1. `sql/esquema.sql`
    2. `sql/datos_prueba.sql`
    3. `sql/semana4_seguridad.sql`: agrega contraseña y rol a cada usuario. Todos tienen la clave `clave123`; Ana es ADMIN y el resto son USER.
2. En `application.properties`, pon tu contraseña de PostgreSQL.
3. Ejecuta la aplicación. Si arranca, abre [http://localhost:8080/swagger-ui.html](http://localhost:8080/swagger-ui.html): es la documentación interactiva de tu API.
4. Prueba el login: ejecuta `POST /auth/login` en `peticiones.http` o en Swagger con `{"email": "ana@mail.cl", "password": "clave123"}`. Debe devolver un token.

**Para usar un token en Swagger:** copia el token del login, aprieta **Authorize** (arriba a la derecha), pégalo y confirma. Desde ahí, Swagger lo envía en cada petición.

## Qué ya viene hecho

| Pieza | Dónde | Para qué te sirve |
| --- | --- | --- |
| Registro y login con JWT | `seguridad/AuthController`, `AuthService`, `TokenService` | Modelo de `@Valid` y de cómo se arma un token |
| Configuración de seguridad | `seguridad/SeguridadConfig` | Le faltan las reglas de canchas y usuarios (TODO 4) |
| Excepciones propias | `error/` | Los servicios ya lanzan `RecursoNoEncontradoException`, `ConflictoException`, etc. |
| Manejador de errores | `error/ManejadorErrores` | Le faltan dos métodos (TODO 2) |
| Swagger | `seguridad/OpenApiConfig` | Documentación en `/swagger-ui.html` |
| Reservas a nombre del token | `ReservaController.crear` | Modelo de `@AuthenticationPrincipal Jwt` |

## Lo que tienes que hacer

Cada TODO en el código explica qué escribir y qué archivo copiar como modelo.

1. **TODO 1, validación:** anotaciones en `CanchaRequest` y `ReservaRequest`, y `@Valid` en los controladores.
2. **TODO 2, errores:** en `ManejadorErrores`, el 409 para `ConflictoException` y el 400 con el mapa de `errores` para la validación.
3. **TODO 3, regla de no solapamiento:** la consulta JPQL `contarSolapes` en `ReservaRepository`, y en `ReservaService.crear` las reglas del horario (400) y del solape (409).
4. **TODO 4, seguridad:** en `SeguridadConfig`, las reglas de canchas y usuarios; en `ReservaController`, `GET /reservas/mias`.
5. **Git:** al menos 4 commits en `curso-web/semana4`, uno por TODO.

## Cómo comprobar tu trabajo

Primero vuelve a ejecutar los tres scripts de `sql/` en pgAdmin, porque las pruebas a mano cambian la base. Luego ejecuta los tests: en VS Code, pestaña **Testing** > **Run Tests**; o en la terminal, `mvn test` (o `./mvnw test` si copiaste el wrapper).

Son 25 tests. Al empezar pasa más o menos la mitad: los que prueban lo que ya viene hecho.

| Clase de test | Qué revisa | Depende de |
| --- | --- | --- |
| `AuthApiTest` (5) | Login, registro, clave oculta | TODO 2 para el email repetido y el email inválido |
| `ValidacionApiTest` (5) | Datos inválidos → 400 con `errores` | TODO 1, TODO 2 y TODO 3b |
| `ReservaApiTest` (7) | Solapes, bordes, reservas a nombre del token, `/mias`, 404 | TODO 3 y TODO 4b |
| `SeguridadApiTest` (8) | 401, 403 y quién puede qué | TODO 4a |

## Cómo se evalúa

| Criterio | Se espera |
| --- | --- |
| Funciona | Los 25 tests pasan |
| Mensajes | Cada error explica en español qué está mal (prueba con `peticiones.http` y lee las respuestas) |
| Capas | La validación de forma va en el DTO; las reglas que comparan datos o consultan la base, en el servicio |
| Git | Al menos 4 commits con mensajes descriptivos |
| Explicación | En la próxima clase explicas la diferencia entre 401 y 403, y qué trae un token por dentro (pégalo en jwt.io) |

## Desafío opcional

Hoy cualquier usuario con token puede cancelar la reserva de otro. Haz que solo la pueda cancelar su dueño o un ADMIN, y que en otro caso responda **403**. Pistas:

- En el controlador, recibe `@AuthenticationPrincipal Jwt token` y pasa al servicio el `uid` y los roles (`token.getClaimAsStringList("roles")`).
- En el servicio, compara el usuario de la reserva con el del token.
- Crea una excepción `AccesoDenegadoException` y agrégala al manejador con `HttpStatus.FORBIDDEN`.
