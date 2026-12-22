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

    // TODO 2a: un método que atrape ConflictoException y responda 409 (HttpStatus.CONFLICT)
    // con el título "Conflicto". Copia la forma de noEncontrado().

    @ExceptionHandler(ReglaNegocioException.class)
    public ProblemDetail reglaNegocio(ReglaNegocioException e) {
        return problema(HttpStatus.BAD_REQUEST, "Regla de negocio", e.getMessage());
    }

    @ExceptionHandler(CredencialesInvalidasException.class)
    public ProblemDetail credenciales(CredencialesInvalidasException e) {
        return problema(HttpStatus.UNAUTHORIZED, "Credenciales inválidas", e.getMessage());
    }

    // TODO 2b: un método que atrape MethodArgumentNotValidException (falló un @Valid)
    // y responda 400 (HttpStatus.BAD_REQUEST) con el título "Datos inválidos" y además
    // una propiedad "errores": un mapa campo -> mensaje. Pasos:
    //   1. Map<String, String> errores = new LinkedHashMap<>();
    //   2. Recorre e.getBindingResult().getFieldErrors(); de cada FieldError usa
    //      getField() (el nombre del campo) y getDefaultMessage() (el message de la anotación).
    //   3. ProblemDetail p = problema(...);  p.setProperty("errores", errores);  return p;
    // El JSON debe quedar así:
    //   {"title": "Datos inválidos", "status": 400, ..., "errores": {"precioHora": "El precio..."}}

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
