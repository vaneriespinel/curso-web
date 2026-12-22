package cl.curso.reservas.dto;

/**
 * Cuerpo de POST /canchas y PUT /canchas/{id}.
 *
 * TODO 1a: agrega las anotaciones de validación (paquete jakarta.validation.constraints).
 * Modelo: RegistroRequest.java. Reglas (las mismas de los CHECK de la tabla, semana 2):
 *   nombre      obligatorio y no vacío (@NotBlank), máximo 50 caracteres (@Size)
 *   deporte     obligatorio; solo FUTBOL, TENIS, PADEL o BASQUETBOL
 *               (@Pattern(regexp = "FUTBOL|TENIS|PADEL|BASQUETBOL", message = "..."))
 *   precioHora  obligatorio (@NotNull) y mayor que 0 (@Positive)
 *   activa      opcional: sin anotaciones
 * Escribe un message en español en cada una: es lo que verá quien use la API.
 */
public record CanchaRequest(String nombre, String deporte, Integer precioHora, Boolean activa) {
}
