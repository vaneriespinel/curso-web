package cl.curso.reservas.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

/**
 * Cuerpo de POST /canchas y PUT /canchas/{id}.
 *
 * Validación (paquete jakarta.validation.constraints).
 * Modelo: RegistroRequest.java. Reglas (las mismas de los CHECK de la tabla, semana 2):
 *   nombre      obligatorio y no vacío (@NotBlank), máximo 50 caracteres (@Size)
 *   deporte     obligatorio; solo FUTBOL, TENIS, PADEL o BASQUETBOL
 *               (@Pattern(regexp = "FUTBOL|TENIS|PADEL|BASQUETBOL", message = "..."))
 *   precioHora  obligatorio (@NotNull) y mayor que 0 (@Positive)
 *   activa      opcional: sin anotaciones
 * Escribe un message en español en cada una: es lo que verá quien use la API.
 */
public record CanchaRequest(

        @NotBlank(message = "El nombre es obligatorio")
        @Size(max = 50, message = "El nombre no puede tener más de 50 caracteres")
        String nombre,

        @NotNull(message = "El deporte es obligatorio")
        @Pattern(regexp = "FUTBOL|TENIS|PADEL|BASQUETBOL",
                 message = "El deporte debe ser FUTBOL, TENIS, PADEL o BASQUETBOL")
        String deporte,

        @NotNull(message = "El precio por hora es obligatorio")
        @Positive(message = "El precio por hora debe ser mayor que 0")
        Integer precioHora,

        Boolean activa) {   // opcional: sin anotaciones
}
