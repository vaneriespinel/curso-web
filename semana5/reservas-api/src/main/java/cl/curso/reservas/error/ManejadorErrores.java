package cl.curso.reservas.error;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Manejador GLOBAL de errores: atrapa las excepciones que salen de CUALQUIER
 * controlador y las convierte en una respuesta HTTP con el código correcto.
 *
 * Todas las respuestas usan el formato estándar "Problem Details" (RFC 9457):
 *   {"type": "about:blank", "title": "Conflicto", "status": 409,
 *    "detail": "La cancha ya está reservada en ese horario", "instance": "/reservas"}
 *
 * Gracias a esta clase, los controladores y servicios ya no necesitan try/catch
 * ni ResponseStatusException: solo lanzan la excepción que corresponde.
 */
@RestControllerAdvice
public class ManejadorErrores {

    @ExceptionHandler(RecursoNoEncontradoException.class)
    public ProblemDetail noEncontrado(RecursoNoEncontradoException e) {
        return problema(HttpStatus.NOT_FOUND, "Recurso no encontrado", e.getMessage());
    }

    @ExceptionHandler(ConflictoException.class)
    public ProblemDetail conflicto(ConflictoException e) {
        return problema(HttpStatus.CONFLICT, "Conflicto", e.getMessage());
    }

    @ExceptionHandler(ReglaNegocioException.class)
    public ProblemDetail reglaNegocio(ReglaNegocioException e) {
        return problema(HttpStatus.BAD_REQUEST, "Regla de negocio", e.getMessage());
    }

    @ExceptionHandler(CredencialesInvalidasException.class)
    public ProblemDetail credenciales(CredencialesInvalidasException e) {
        return problema(HttpStatus.UNAUTHORIZED, "Credenciales inválidas", e.getMessage());
    }

    /**
     * Falló alguna anotación de un DTO con @Valid (@NotBlank, @Positive, ...).
     * Se agrega "errores": un mapa campo -> mensaje, para que el cliente sepa
     * exactamente qué corregir:
     *   "errores": {"precioHora": "El precio por hora debe ser mayor que 0"}
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ProblemDetail validacion(MethodArgumentNotValidException e) {
        Map<String, String> errores = new LinkedHashMap<>();
        for (FieldError campo : e.getBindingResult().getFieldErrors()) {
            errores.putIfAbsent(campo.getField(), campo.getDefaultMessage());
        }
        ProblemDetail p = problema(HttpStatus.BAD_REQUEST, "Datos inválidos", "Revisa los campos indicados en 'errores'");
        p.setProperty("errores", errores);
        return p;
    }

    /**
     * Última línea de defensa: la base rechazó algo (UNIQUE, CHECK, clave foránea)
     * que la validación de Java no detectó. Por ejemplo, un nombre de cancha repetido.
     */
    @ExceptionHandler(DataIntegrityViolationException.class)
    public ProblemDetail integridad(DataIntegrityViolationException e) {
        return problema(HttpStatus.CONFLICT, "Conflicto con los datos guardados",
                "Los datos chocan con una restricción de la base (por ejemplo, un valor repetido)");
    }

    private ProblemDetail problema(HttpStatus estado, String titulo, String detalle) {
        ProblemDetail p = ProblemDetail.forStatusAndDetail(estado, detalle);
        p.setTitle(titulo);
        return p;
    }
}
