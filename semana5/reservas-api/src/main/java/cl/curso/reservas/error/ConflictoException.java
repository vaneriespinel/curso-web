package cl.curso.reservas.error;

/**
 * La petición choca con el estado actual: un email repetido, una reserva que se solapa.
 * ManejadorErrores la convierte en una respuesta 409 Conflict.
 */
public class ConflictoException extends RuntimeException {

    public ConflictoException(String mensaje) {
        super(mensaje);
    }
}
