package cl.curso.reservas.dto;

import jakarta.validation.constraints.NotBlank;

/** Cuerpo de POST /auth/login:  {"email": "ana@mail.cl", "password": "clave123"} */
public record LoginRequest(
        @NotBlank(message = "El email es obligatorio") String email,
        @NotBlank(message = "La contraseña es obligatoria") String password) {
}
