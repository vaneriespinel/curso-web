package cl.curso.reservas.dto;

/**
 * Respuesta de un login correcto:
 *   {"token": "eyJhbGciOi...", "tipo": "Bearer", "expiraEnSegundos": 3600}
 * El cliente debe enviar el token en cada petición, en la cabecera
 *   Authorization: Bearer eyJhbGciOi...
 */
public record LoginResponse(String token, String tipo, long expiraEnSegundos) {
}
