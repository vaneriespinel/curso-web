# ¿Aguanta reservas-api?

> Media página. Modelo: `ejemplos/optimizacion-biblioteca.md`.
> Escenario: el recinto crece y tiene **10.000 usuarios registrados**.

## 1. ¿Cuánta carga recibe?

<!-- Completa la tabla con tus supuestos y haz la cuenta (1 día = 86.400 segundos). -->

| Dato | Supuesto | Cuenta |
|---|---|---|
| Usuarios registrados | | 10.000 |
| Activos en un día | | |
| Peticiones por usuario activo | | |
| Peticiones al día | | |
| Promedio por segundo | | |
| Pico (¿a qué hora? ¿cuántas veces el promedio?) | | |

**Conclusión:** <!-- ¿Hace falta escalar? -->

## 2. Un índice

<!-- ¿Qué consulta se ejecuta cada vez que alguien reserva?
     (pista: la que revisa si el horario choca con otra reserva).
     Escribe el CREATE INDEX y explica en una línea por qué ayuda. -->

```sql

```

## 3. Caché

<!-- Al menos 3 filas. Ideas: la lista de canchas, mis reservas, si un horario está libre. -->

| Dato | ¿Caché? | Por qué |
|---|---|---|
| | | |
| | | |
| | | |
