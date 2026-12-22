package cl.curso.reservas.dto;

/** Cuerpo de POST /usuarios:  {"nombre": "...", "email": "...", "telefono": "..."} */
public record UsuarioRequest(String nombre, String email, String telefono) {
}
