# ¿Aguanta reservas-api?

> Media página. Modelo: `ejemplos/optimizacion-biblioteca.md`.
> Escenario: el recinto crece y tiene **10.000 usuarios registrados**.

## 1. ¿Cuánta carga recibe?

| Dato | Supuesto | Cuenta |
|---|---|---|
| Usuarios registrados | recinto deportivo grande | 10.000 |
| Activos en un día | 15% (la gente reserva 1 o 2 veces por semana) | 1.500 |
| Peticiones por usuario activo | login, ver canchas, mis reservas, intentar reservar 1–2 veces, cancelar a veces | 15 |
| Peticiones al día | 1.500 × 15 | 22.500 |
| Promedio por segundo | 22.500 / 86.400 | ≈ 0,26 req/s |
| Pico (¿a qué hora? ¿cuántas veces el promedio?) | entre 18:00 y 21:00 todos quieren cancha después del trabajo: ×10 | ≈ 2,6 req/s |

**Conclusión:** una sola API Spring Boot con una base PostgreSQL atiende cientos de peticiones por segundo; incluso el pico (≈ 3 req/s) está muy lejos de ese límite. **No hace falta escalar.** Lo que sí conviene cuidar es que las consultas frecuentes sean rápidas cuando la tabla `reserva` crezca (con 10.000 usuarios, decenas de miles de reservas al año).

## 2. Un índice

Cada vez que alguien reserva, la API revisa si el horario choca (`contarSolapes`). Esa consulta **siempre** filtra por cancha y fecha con igualdad:

```sql
SELECT count(*) FROM reserva
WHERE cancha_id = 3 AND fecha = '2026-12-20' AND estado = 'CONFIRMADA'
  AND hora_inicio < '11:00' AND '10:00' < hora_fin;

CREATE INDEX idx_reserva_cancha_fecha ON reserva (cancha_id, fecha);
```

Sin índice, PostgreSQL lee **todas** las reservas de la historia para revisar un solo día; con el índice va directo a las pocas reservas de esa cancha ese día (como mucho unas 15). `cancha_id` va primero porque también sirve para `GET /reservas?canchaId=3`. Para `GET /reservas/mias` convendría además `CREATE INDEX idx_reserva_usuario ON reserva (usuario_id);`. El login busca por `email`, que ya tiene índice por ser `UNIQUE`.

## 3. Caché

| Dato | ¿Caché? | Por qué |
|---|---|---|
| Lista de canchas (`GET /canchas`) | **Sí**, 5 minutos | Se pide cada vez que alguien abre la página y casi nunca cambia (solo un ADMIN la modifica). Al crear o editar una cancha se borra la caché. |
| Mis reservas (`GET /reservas/mias`) | **No** | Es distinta para cada usuario y cambia justo después de reservar o cancelar: si estuviera en caché, la persona no vería la reserva que acaba de hacer. |
| Si un horario está libre, para **reservar** | **No** | Con un dato viejo, dos personas podrían reservar la misma cancha a la misma hora. Se revisa siempre en la base (y es rápido gracias al índice). |
| El token JWT | No hace falta | La API no busca nada en la base para validarlo: revisa la firma y la fecha de expiración. Ya es "gratis". |
