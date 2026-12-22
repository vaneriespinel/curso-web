package cl.curso.reservas.dto;

import cl.curso.reservas.modelo.Usuario;

/**
 * Lo que la API muestra de un usuario. Desde la semana 4 la entidad Usuario
 * tiene passwordHash, así que ya NO se devuelve directamente: este DTO deja
 * fuera el hash a propósito.
 */
public record UsuarioResponse(Integer id, String nombre, String email, String telefono, String rol) {

    public static UsuarioResponse desde(Usuario u) {
        return new UsuarioResponse(u.getId(), u.getNombre(), u.getEmail(), u.getTelefono(), u.getRol());
    }
}
