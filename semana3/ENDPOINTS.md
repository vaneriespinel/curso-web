# Diseño de la API de reservas

**Paso 1 de la tarea, antes de programar.** Completa las columnas vacías de las filas de canchas y reservas. Las filas de usuarios están resueltas como ejemplo.

Los métodos y las URL ya están fijados, porque los tests los usan. Tu trabajo es decidir qué recibe cada endpoint, qué código responde cuando todo sale bien y qué errores puede dar.

| Método | URL | Cuerpo de la petición | Respuesta exitosa | Errores |
| --- | --- | --- | --- | --- |
| GET | `/usuarios` | — | 200 + lista de usuarios | — |
| GET | `/usuarios/{id}` | — | 200 + el usuario | 404 si no existe |
| POST | `/usuarios` | `{"nombre", "email", "telefono"}` | 201 + el usuario creado + `Location` | 400 si falta nombre o email; 409 si el email ya existe |
| GET | `/canchas` | — | 200 + lista de canchas (ordenadas por id) | — |
| GET | `/canchas/{id}` | — | 200 + la cancha | 404 si no existe |
| POST | `/canchas` | `{"nombre", "deporte", "precioHora", "activa"}` (`activa` es opcional: si no viene, queda en `true`) | 201 + la cancha creada + `Location` | 400 si falta nombre, deporte o precioHora |
| PUT | `/canchas/{id}` | `{"nombre", "deporte", "precioHora", "activa"}` (si `activa` no viene, no cambia) | 200 + la cancha modificada | 400 si faltan datos; 404 si no existe |
| GET | `/reservas` | — (filtros opcionales `?canchaId=` y `?fecha=`) | 200 + lista de reservas (por fecha y hora de inicio) | — |
| GET | `/reservas/{id}` | — | 200 + la reserva | 404 si no existe |
| POST | `/reservas` | `{"canchaId", "usuarioId", "fecha", "horaInicio", "horaFin"}` | 201 + la reserva creada (estado `CONFIRMADA`) + `Location` | 400 si faltan datos o si la cancha o el usuario no existen |
| POST | `/reservas/{id}/cancelar` | — | 200 + la reserva con estado `CANCELADA` | 404 si no existe |

**Pregunta para responder aquí:** ¿por qué cancelar una reserva es un `POST` a `/reservas/{id}/cancelar` y no un `DELETE /reservas/{id}`?

Tu respuesta: porque cancelar no es borrar. Un `DELETE` dice "elimina este recurso", y después un `GET /reservas/{id}` debería dar 404. Pero una reserva cancelada sigue existiendo: la fila queda en la base con estado `CANCELADA`, conserva su historial (quién reservó, cuándo, si tenía un pago) y se puede seguir consultando. Lo que hacemos es una **acción** que cambia el estado del recurso, y para acciones que no son crear, leer, reemplazar ni borrar se usa `POST` a una sub-ruta con el nombre de la acción (`/cancelar`). Además, si borráramos la fila, el pago asociado quedaría apuntando a una reserva que no existe (la clave foránea no lo permitiría).
