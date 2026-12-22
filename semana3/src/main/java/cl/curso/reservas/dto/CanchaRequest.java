package cl.curso.reservas.dto;

/**
 * Cuerpo de POST /canchas y PUT /canchas/{id}:
 *   {"nombre": "Tenis 3", "deporte": "TENIS", "precioHora": 16000, "activa": true}
 * activa es opcional: si no viene, al crear queda en true y al modificar no cambia.
 */
public record CanchaRequest(String nombre, String deporte, Integer precioHora, Boolean activa) {
}
