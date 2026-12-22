# API de reservas — semana 4

Las columnas nuevas respecto de la semana 3 son **Quién puede** y los errores 400, 401, 403 y 409.

Todos los errores responden con el formato *Problem Details*:

```json
{"type": "about:blank", "title": "Conflicto", "status": 409,
 "detail": "La cancha Tenis 1 ya está reservada en ese horario", "instance": "/reservas"}
```

Los errores de validación agregan `"errores": {"campo": "mensaje"}`.

| Método | URL | Quién puede | Éxito | Errores |
| --- | --- | --- | --- | --- |
| POST | `/auth/registro` | Cualquiera | 201 + usuario (sin la clave) | 400 datos inválidos; 409 email repetido |
| POST | `/auth/login` | Cualquiera | 200 + `{"token", "tipo", "expiraEnSegundos"}` | 400 faltan datos; 401 email o clave incorrectos |
| GET | `/canchas` | Cualquiera | 200 + lista | — |
| GET | `/canchas/{id}` | Cualquiera | 200 + cancha | 404 |
| POST | `/canchas` | ADMIN | 201 + cancha | 400; 401 sin token; 403 no es ADMIN; 409 nombre repetido |
| PUT | `/canchas/{id}` | ADMIN | 200 + cancha | 400; 401; 403; 404 |
| GET | `/usuarios` | ADMIN | 200 + lista (sin claves) | 401; 403 |
| GET | `/usuarios/{id}` | ADMIN | 200 + usuario | 401; 403; 404 |
| GET | `/usuarios/{id}/reservas` | ADMIN | 200 + lista | 401; 403; 404 |
| GET | `/reservas` | Con token | 200 + lista (filtros `?canchaId=` y `?fecha=`) | 401 |
| GET | `/reservas/mias` | Con token | 200 + reservas del usuario del token | 401 |
| GET | `/reservas/{id}` | Con token | 200 + reserva | 401; 404 |
| POST | `/reservas` | Con token | 201 + reserva a nombre del usuario del token | 400 datos inválidos, horario al revés o cancha inexistente o inactiva; 401; 409 se solapa |
| POST | `/reservas/{id}/cancelar` | Con token | 200 + reserva `CANCELADA` | 401; 404 |

**401 vs 403.** 401 significa "no sé quién eres" (falta el token o es inválido). 403 significa "sé quién eres, pero no tienes permiso" (por ejemplo, un USER que intenta crear una cancha).
