# Tarea 5: una página web para tu API

**Tiempo estimado:** 5–6 horas (incluye el auto-estudio).
**Entregas:**
1. `reservas-api` con CORS (un archivo Java copiado + una línea)
2. `web/app.js` con los TODO 1 a 5
3. `OPTIMIZACION.md` completo (media página)

---

## Parte 0: auto-estudio (≈ 1,5 h, antes de programar)

| Tema | Recurso | Tiempo |
|---|---|---|
| JavaScript para quien ya sabe programar | MDN, "A re-introduction to JavaScript" (se puede leer con el traductor del navegador): variables, funciones, arreglos, objetos | 40 min |
| El DOM | MDN, "Introduction to the DOM" + releer `ejemplos/js-basico/02_dom.html` | 20 min |
| `fetch` | MDN, "Using the Fetch API" (hasta "Supplying request options") | 15 min |
| Formularios | MDN, "Your first form" (la parte de HTML; el envío lo hacemos con `fetch`) | 15 min |

Mientras lees, ten abierto `ejemplos/js-basico/01_javascript.html` y modifícalo: es la forma más rápida de aprender.

---

## Parte 1: CORS en la API (≈ 15 min)

Trabaja en `tarea/reservas-api` (es la solución de la semana 4; también puedes usar la tuya si pasaba los 25 tests).

1. Copia `ejemplos/biblioteca-api/src/main/java/cl/curso/biblioteca/seguridad/CorsConfig.java` a
   `tarea/reservas-api/src/main/java/cl/curso/reservas/seguridad/` y **cambia la primera línea** a
   `package cl.curso.reservas.seguridad;`
2. En `SeguridadConfig.java` busca el comentario `TODO semana 5` y agrega ahí la línea
   `.cors(Customizer.withDefaults())` (y el import `org.springframework.security.config.Customizer`).
   Mira cómo quedó en `ejemplos/biblioteca-api`: es idéntico.
3. `mvn test` → los 25 tests de la semana 4 deben seguir pasando.

Levanta la API (`ReservasApiApplication` en VS Code, o `mvn spring-boot:run`).
La base `reservas` debe tener los 3 scripts de la semana 4 (`esquema.sql`, `datos_prueba.sql`, `semana4_seguridad.sql`).
**Consejo:** antes de verificar la Parte 2, vuelve a ejecutar los tres scripts, así los datos están como en la lista de abajo.

---

## Parte 2: la página (≈ 3 h)

Necesitas **Node.js** (versión LTS, 22 o superior; `node -v` para comprobar). En una terminal, dentro de `tarea/web`:

```
npm install      # solo la primera vez: descarga Vite, el servidor de desarrollo
npm run dev      # abre la página en http://localhost:5500 y la recarga al guardar
```

Siempre en el puerto **5500**: es el único origen que la API acepta. Para detenerlo: `Ctrl + C`.

El HTML y el CSS ya están hechos. Todo tu trabajo está en `web/app.js`:

| TODO | Qué hace | Endpoint |
|---|---|---|
| 1 | Llena la tabla de canchas y el `<select>` | `GET /canchas` |
| 2 | Login: guarda el token | `POST /auth/login` |
| 3 | Lista "mis reservas" | `GET /reservas/mias` |
| 4 | Crea una reserva y muestra el error si falla | `POST /reservas` |
| 5 | Botón "Cancelar" en cada reserva confirmada | `POST /reservas/{id}/cancelar` |

Cada TODO dice paso a paso qué hacer. El modelo es `ejemplos/web-biblioteca/app.js`.
El TODO 1 lo empezamos juntos en clase.

### Lista de verificación (auto-corrección)

Ve marcando. Todas las contraseñas son `clave123`. Ten la consola (F12) abierta: no debe aparecer
ningún `Uncaught ...` (error de tu JavaScript). Las líneas `Failed to load resource: ... 409 (Conflict)`
son **normales**: el navegador anota cada respuesta de error, incluidas las que provocas a propósito.

- [ ] **Al abrir:** la tabla muestra **6 canchas**; "Tenis 2" aparece en gris y dice "Fuera de servicio".
- [ ] **Login incorrecto** (`luis@mail.cl` / `otra`): mensaje rojo "Email o contraseña incorrectos".
- [ ] **Login correcto** (`luis@mail.cl`): desaparece el formulario, aparece el email y "Salir".
- [ ] El `<select>` de cancha tiene **5 opciones** (no aparece Tenis 2).
- [ ] **Mis reservas de Luis: 5**, todas CONFIRMADA (Tenis 1, Fútbol 1, Fútbol 2, Pádel 1, Fútbol 1).
- [ ] **Reserva que choca:** Tenis 1, 2026-11-06, 10:30 a 11:30 → mensaje rojo
      "La cancha Tenis 1 ya está reservada en ese horario" (409).
- [ ] **Horario al revés:** cualquier cancha, 20:00 a 19:00 → "La hora de fin debe ser posterior a la hora de inicio" (400).
- [ ] **Reserva válida:** Pádel 1, 2026-12-20, 10:00 a 11:00 → mensaje verde y la lista pasa a **6**.
- [ ] **Cancelar** esa reserva nueva: queda tachada, dice CANCELADA y ya no tiene botón. La lista sigue en 6.
- [ ] **Recargar la página (F5):** sigues con sesión y ves tus reservas (el token está en `sessionStorage`).
- [ ] **Salir:** vuelve el formulario de login y desaparece "Nueva reserva".
- [ ] En la pestaña **Red (Network)** de F12, la petición a `/reservas/mias` lleva la cabecera
      `Authorization: Bearer eyJ...`.

### Desafío opcional

Entra como `ana@mail.cl` (ADMIN): aparece "Nueva cancha". Haz que funcione (`POST /canchas`).
Envía el precio vacío y comprueba que se ve el mensaje del campo (`errores`).
Luego entra como Luis y llama a `POST /canchas` a mano desde la consola:
```js
await api("/canchas", { metodo: "POST", cuerpo: { nombre: "X", deporte: "TENIS", precioHora: 1 } })
```
Debe fallar con 403. **Esconder un botón no es seguridad: la seguridad está en la API.**

---

## Parte 3: optimización (≈ 30 min)

Completa `OPTIMIZACION.md` (media página). El modelo es `ejemplos/optimizacion-biblioteca.md`:
estimar la carga, proponer un índice y decidir qué guardar en caché. Todo está en las diapositivas 4 a 6.

---

## Si algo no funciona

| En la consola (F12) | Causa probable |
|---|---|
| `Failed to fetch` | La API no está corriendo |
| `blocked by CORS policy` | Falta `CorsConfig.java` o la línea `.cors(...)`, o la página no está en el puerto 5500 |
| `Port 5500 is in use` | Ya hay otro `npm run dev` abierto (por ejemplo el de los ejemplos): detenlo con `Ctrl + C` |
| `Uncaught TypeError: ... is null` | Un `querySelector` con un id mal escrito |
| `Uncaught SyntaxError` | Paréntesis o llaves sin cerrar; la línea viene en el mensaje |
| 401 en `/reservas/mias` | No hay token: revisa que el login llame a `guardarSesion` |
| La lista sale duplicada | Falta vaciar (`innerHTML = ""`) antes de dibujar |
| `CorsConfig.java` aparece en rojo en VS Code | La línea `package` no coincide con la carpeta: debe ser `cl.curso.reservas.seguridad` |
