package cl.curso.reservas.error;

/**
 * Los datos tienen la forma correcta pero rompen una regla: hora de fin antes que la de inicio, una cancha que no existe.
 * ManejadorErrores la convierte en una respuesta 400 Bad Request.
 */
public class ReglaNegocioException extends RuntimeException {

    public ReglaNegocioException(String mensaje) {
        super(mensaje);
    }
}
