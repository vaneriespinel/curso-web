package cl.curso.reservas.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Cuerpo de POST /auth/registro. Cada anotación es una regla:
 * si alguna no se cumple y el controlador usa @Valid, Spring responde 400
 * sin llegar a ejecutar el servicio.
 */
public record RegistroRequest(

        @NotBlank(message = "El nombre es obligatorio")
        @Size(max = 100, message = "El nombre no puede tener más de 100 caracteres")
        String nombre,

        @NotBlank(message = "El email es obligatorio")
        @Email(message = "El email no tiene un formato válido")
        String email,

        @Size(max = 20, message = "El teléfono no puede tener más de 20 caracteres")
        String telefono,      // opcional: sin @NotBlank

        @NotBlank(message = "La contraseña es obligatoria")
        @Size(min = 8, message = "La contraseña debe tener al menos 8 caracteres")
        String password) {
}
