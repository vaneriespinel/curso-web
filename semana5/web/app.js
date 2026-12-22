// =====================================================================
// Tarea 5: página web para reservas-api.
//
// El HTML (index.html) y los estilos (estilos.css) ya están hechos:
// tu trabajo está en ESTE archivo, en los bloques TODO 1 a 5.
//
// Antes de empezar:
//   1. reservas-api corriendo en http://localhost:8080 con CORS (Parte 1 del README)
//   2. En esta carpeta: npm install (la primera vez) y npm run dev
//   3. Consola del navegador abierta (F12): ahí aparecen tus errores
//
// Modelo a seguir: semana5/ejemplos/web-biblioteca/app.js
// =====================================================================

const API = "http://localhost:8080";

// ---------- Elementos de la página (ya buscados) ----------
const formLogin = document.querySelector("#form-login");
const zonaSesion = document.querySelector("#sesion");
const usuarioActual = document.querySelector("#usuario-actual");
const botonSalir = document.querySelector("#salir");
const zonaPrivada = document.querySelector("#zona-privada");
const zonaAdmin = document.querySelector("#zona-admin");
const tablaCanchas = document.querySelector("#tabla-canchas");
const selectCancha = document.querySelector("#cancha");
const formReserva = document.querySelector("#form-reserva");
const listaReservas = document.querySelector("#mis-reservas");
const formCancha = document.querySelector("#form-cancha");
const mensaje = document.querySelector("#mensaje");

// =====================================================================
// YA HECHO: no necesitas cambiar nada de esta parte, pero léela entera.
// =====================================================================
function guardarSesion(token, email) {
  sessionStorage.setItem("token", token);
  sessionStorage.setItem("email", email);
}

function leerToken() {
  return sessionStorage.getItem("token");
}

/** Lee los roles del token (la parte del medio es JSON en base64). */
function rolesDelToken() {
  const token = leerToken();
  if (!token) return [];
  try {
    const base64 = token.split(".")[1].replace(/-/g, "+").replace(/_/g, "/");
    return JSON.parse(atob(base64)).roles ?? [];
  } catch {
    return [];
  }
}

/**
 * Hace una petición a la API y devuelve el JSON de la respuesta.
 *   await api("/canchas")                                   -> GET
 *   await api("/reservas", { metodo: "POST", cuerpo: {...} }) -> POST con JSON
 * Si hay token, agrega "Authorization: Bearer ...".
 * Si la API responde con error, LANZA un Error con:
 *   error.message  -> el "detail" de Problem Details
 *   error.status   -> 400, 401, 403, 404, 409...
 *   error.errores  -> { campo: mensaje } en los 400 de validación (o undefined)
 */
async function api(ruta, { metodo = "GET", cuerpo } = {}) {
  const cabeceras = {};
  if (cuerpo !== undefined) cabeceras["Content-Type"] = "application/json";
  const token = leerToken();
  if (token) cabeceras["Authorization"] = `Bearer ${token}`;

  const respuesta = await fetch(API + ruta, {
    method: metodo,
    headers: cabeceras,
    body: cuerpo === undefined ? undefined : JSON.stringify(cuerpo),
  });

  const datos = respuesta.status === 204 ? null : await respuesta.json().catch(() => null);

  if (!respuesta.ok) {
    if (respuesta.status === 401 && token) {
      sessionStorage.clear();
      actualizarSesion();
    }
    const error = new Error(datos?.detail ?? mensajeSegunCodigo(respuesta.status));
    error.status = respuesta.status;
    error.errores = datos?.errores;
    throw error;
  }
  return datos;
}

function mensajeSegunCodigo(status) {
  if (status === 401) return "Tienes que iniciar sesión";
  if (status === 403) return "No tienes permiso para hacer esto";
  return `La API respondió ${status}`;
}

/** Muestra un mensaje arriba de la página. tipo: "ok" (verde) o "error" (rojo). */
function mostrarMensaje(texto, tipo = "ok") {
  mensaje.textContent = texto;
  mensaje.className = `mensaje ${tipo}`;
}

/** Muestra un error de api(); si trae "errores" (campo -> mensaje), los lista. */
function mostrarError(error) {
  let texto = error.message;
  if (error.errores) {
    for (const [campo, problema] of Object.entries(error.errores)) {
      texto += `\n• ${campo}: ${problema}`;
    }
  }
  mostrarMensaje(texto, "error");
}

/** Muestra u oculta las zonas de la página según haya sesión (y rol ADMIN). */
function actualizarSesion() {
  const hayToken = leerToken() !== null;
  formLogin.classList.toggle("oculto", hayToken);
  zonaSesion.classList.toggle("oculto", !hayToken);
  zonaPrivada.classList.toggle("oculto", !hayToken);
  zonaAdmin.classList.toggle("oculto", !rolesDelToken().includes("ADMIN"));
  usuarioActual.textContent = sessionStorage.getItem("email") ?? "";
}

botonSalir.addEventListener("click", () => {
  sessionStorage.clear();
  actualizarSesion();
  mostrarMensaje("Sesión cerrada");
});

// =====================================================================
// TODO 1: cargar las canchas (GET /canchas, público)
//
// Cada cancha llega así: {id, nombre, deporte, precioHora, activa}
//   a) Vacía tablaCanchas y selectCancha (innerHTML = "").
//   b) Por cada cancha, agrega a tablaCanchas una <tr> con 4 <td>:
//      nombre, deporte, precio ("$30.000": usa precioHora.toLocaleString("es-CL")),
//      y "Disponible" o "Fuera de servicio" según activa.
//      Si no está activa, ponle a la <tr> la clase "inactiva".
//   c) Si está activa, agrega a selectCancha un <option> con value = id
//      y texto = nombre.
//   d) Si falla, muestra el error con mostrarMensaje(..., "error").
// Pista: usa textContent, nunca innerHTML con datos que vienen de la API.
// =====================================================================
async function cargarCanchas() {
  try {
    const canchas = await api("/canchas");

    // a) vaciar antes de dibujar (si no, se duplica al recargar)
    tablaCanchas.innerHTML = "";
    selectCancha.innerHTML = "";

    for (const cancha of canchas) {
      // b) una fila con 4 celdas
      const fila = document.createElement("tr");
      if (!cancha.activa) fila.classList.add("inactiva");

      const textos = [
        cancha.nombre,
        cancha.deporte,
        "$" + cancha.precioHora.toLocaleString("es-CL"),
        cancha.activa ? "Disponible" : "Fuera de servicio",
      ];
      for (const texto of textos) {
        const celda = document.createElement("td");
        celda.textContent = texto;          // textContent: nunca innerHTML con datos de la API
        fila.append(celda);
      }
      tablaCanchas.append(fila);

      // c) solo las canchas activas se pueden reservar
      if (cancha.activa) {
        const opcion = document.createElement("option");
        opcion.value = cancha.id;
        opcion.textContent = cancha.nombre;
        selectCancha.append(opcion);
      }
    }
  } catch (error) {
    // d)
    tablaCanchas.innerHTML = "";
    mostrarMensaje(`No se pudieron cargar las canchas: ${error.message}`, "error");
  }
}

// =====================================================================
// TODO 2: login (POST /auth/login con {email, password})
//
//   a) Evita que el formulario recargue la página.
//   b) Lee #email y #password.
//   c) Llama a la API. La respuesta trae {token, tipo, expiraEnSegundos}.
//   d) guardarSesion(token, email), actualizarSesion(), un mensaje de bienvenida
//      y cargarMisReservas().
//   e) Si falla (401), mostrarError(error).
// =====================================================================
formLogin.addEventListener("submit", async (evento) => {
  evento.preventDefault();                                   // a) no recargar la página
  const email = document.querySelector("#email").value;      // b)
  const password = document.querySelector("#password").value;
  try {
    // c) la respuesta trae {token, tipo, expiraEnSegundos}
    const respuesta = await api("/auth/login", { metodo: "POST", cuerpo: { email, password } });
    // d)
    guardarSesion(respuesta.token, email);
    actualizarSesion();
    mostrarMensaje(`Hola, ${email}`);
    cargarMisReservas();
  } catch (error) {
    mostrarError(error);                                     // e) 401: "Email o contraseña incorrectos"
  }
});

// =====================================================================
// TODO 3: mis reservas (GET /reservas/mias, requiere token)
//
// Cada reserva llega así:
//   {id, canchaId, cancha, usuarioId, usuario, fecha, horaInicio, horaFin, estado}
//   con horaInicio = "18:00:00" (usa .slice(0, 5) para mostrar "18:00").
//   a) Vacía listaReservas.
//   b) Si no hay reservas, un <li> que diga "Todavía no tienes reservas".
//   c) Por cada reserva, un <li> con un <span>:
//        "Tenis 1 · 2026-10-05 · 18:00–19:00 · CONFIRMADA"
//      Si está CANCELADA, ponle al <li> la clase "cancelada".
//   d) Si falla, mostrarError(error).
// =====================================================================
async function cargarMisReservas() {
  try {
    const reservas = await api("/reservas/mias");

    listaReservas.innerHTML = "";                            // a)

    if (reservas.length === 0) {                             // b)
      const vacio = document.createElement("li");
      vacio.textContent = "Todavía no tienes reservas";
      listaReservas.append(vacio);
      return;
    }

    for (const r of reservas) {                              // c)
      const item = document.createElement("li");
      if (r.estado === "CANCELADA") item.classList.add("cancelada");

      const texto = document.createElement("span");
      texto.textContent =
        `${r.cancha} · ${r.fecha} · ${r.horaInicio.slice(0, 5)}–${r.horaFin.slice(0, 5)} · ${r.estado}`;
      item.append(texto);

      // TODO 5 a) y b): botón "Cancelar" solo en las confirmadas.
      // Se crea dentro del for, así cada botón "recuerda" su propio r.id.
      if (r.estado === "CONFIRMADA") {
        const boton = document.createElement("button");
        boton.textContent = "Cancelar";
        boton.className = "peligro";
        boton.addEventListener("click", () => cancelar(r.id));
        item.append(boton);
      }
      listaReservas.append(item);
    }
  } catch (error) {
    mostrarError(error);                                     // d)
  }
}

// =====================================================================
// TODO 4: crear una reserva (POST /reservas, requiere token)
//
// Cuerpo: {canchaId, fecha, horaInicio, horaFin}
//   - canchaId es un número: Number(selectCancha.value)
//   - los <input type="date"> y "time" ya entregan "2026-12-10" y "18:00",
//     justo el formato que espera la API.
//   a) Evita que el formulario recargue la página.
//   b) Si sale bien (201): mensaje "Reserva N confirmada...", formReserva.reset()
//      y vuelve a cargar mis reservas.
//   c) Si falla: mostrarError(error). Así se ven el 409 (horario ocupado)
//      y el 400 (por ejemplo, hora de fin antes que la de inicio).
// =====================================================================
formReserva.addEventListener("submit", async (evento) => {
  evento.preventDefault();                                   // a)
  const cuerpo = {
    canchaId: Number(selectCancha.value),
    fecha: document.querySelector("#fecha").value,           // "2026-12-10"
    horaInicio: document.querySelector("#hora-inicio").value, // "18:00"
    horaFin: document.querySelector("#hora-fin").value,
  };
  try {
    const reserva = await api("/reservas", { metodo: "POST", cuerpo });
    // b) 201
    mostrarMensaje(`Reserva ${reserva.id} confirmada: ${reserva.cancha}, ${reserva.fecha} ` +
                   `de ${reserva.horaInicio.slice(0, 5)} a ${reserva.horaFin.slice(0, 5)}`);
    formReserva.reset();
    cargarMisReservas();
  } catch (error) {
    mostrarError(error);                                     // c) 409 horario ocupado, 400 datos inválidos
  }
});

// =====================================================================
// TODO 5: cancelar una reserva (POST /reservas/{id}/cancelar, requiere token)
//
//   a) En TODO 3, a cada reserva CONFIRMADA agrégale (después del <span>)
//      un <button> con texto "Cancelar" y clase "peligro".
//   b) Al hacer clic, llama a la función cancelar(r.id).
//   c) Completa cancelar(id): llama a la API con metodo "POST", muestra
//      "Reserva N cancelada" y vuelve a cargar mis reservas.
//   d) Si falla, mostrarError(error).
// Ojo: el botón se crea DENTRO del for de TODO 3: así cada botón conoce su r.id.
// =====================================================================
async function cancelar(id) {
  try {
    await api(`/reservas/${id}/cancelar`, { metodo: "POST" });   // c)
    mostrarMensaje(`Reserva ${id} cancelada`);
    cargarMisReservas();
  } catch (error) {
    mostrarError(error);                                          // d)
  }
}

// =====================================================================
// DESAFÍO OPCIONAL: la sección "Nueva cancha" ya aparece si entras como
// ADMIN (ana@mail.cl). Haz que formCancha llame a POST /canchas con
// {nombre, deporte, precioHora} y luego recargue las canchas.
// Prueba enviar el precio vacío: ¿qué muestra mostrarError?
// =====================================================================
formCancha.addEventListener("submit", async (evento) => {
  evento.preventDefault();
  const precio = document.querySelector("#nueva-precio").value;
  const cuerpo = {
    nombre: document.querySelector("#nueva-nombre").value,
    deporte: document.querySelector("#nueva-deporte").value,
    // vacío -> null: así la API responde 400 con errores.precioHora
    precioHora: precio === "" ? null : Number(precio),
  };
  try {
    const cancha = await api("/canchas", { metodo: "POST", cuerpo });
    mostrarMensaje(`Cancha "${cancha.nombre}" creada`);
    formCancha.reset();
    cargarCanchas();
  } catch (error) {
    mostrarError(error);   // 400 con el detalle por campo, o 403 si no eres ADMIN
  }
});

// =====================================================================
// Al abrir la página (ya hecho)
// =====================================================================
actualizarSesion();
cargarCanchas();
if (leerToken()) cargarMisReservas();
