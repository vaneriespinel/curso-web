# Diseño de la API de reservas

**Paso 1 de la tarea, antes de programar.** Completa las columnas vacías de las filas de canchas y reservas. Las filas de usuarios están resueltas como ejemplo.

Los métodos y las URL ya están fijados, porque los tests los usan. Tu trabajo es decidir qué recibe cada endpoint, qué código responde cuando todo sale bien y qué errores puede dar.

| Método | URL | Cuerpo de la petición | Respuesta exitosa | Errores |
| --- | --- | --- | --- | --- |
| GET | `/usuarios` | — | 200 + lista de usuarios | — |
| GET | `/usuarios/{id}` | — | 200 + el usuario | 404 si no existe |
| POST | `/usuarios` | `{"nombre", "email", "telefono"}` | 201 + el usuario creado + `Location` | 400 si falta nombre o email; 409 si el email ya existe |
| GET | `/canchas` | | | |
| GET | `/canchas/{id}` | | | |
| POST | `/canchas` | | | |
| PUT | `/canchas/{id}` | | | |
| GET | `/reservas` | | | |
| GET | `/reservas/{id}` | | | |
| POST | `/reservas` | | | |
| POST | `/reservas/{id}/cancelar` | | | |

**Pregunta para responder aquí:** ¿por qué cancelar una reserva es un `POST` a `/reservas/{id}/cancelar` y no un `DELETE /reservas/{id}`?

Tu respuesta:
