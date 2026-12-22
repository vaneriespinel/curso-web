package cl.curso.reservas.error;

/**
 * Lo que se pide no existe (una cancha o reserva con ese id).
 * ManejadorErrores la convierte en una respuesta 404 Not Found.
 */
public class RecursoNoEncontradoException extends RuntimeException {

    public RecursoNoEncontradoException(String mensaje) {
        super(mensaje);
    }
}
