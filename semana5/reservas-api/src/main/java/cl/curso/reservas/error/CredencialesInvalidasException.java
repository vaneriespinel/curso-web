package cl.curso.reservas.error;

/**
 * Email o contraseña incorrectos en el login.
 * ManejadorErrores la convierte en una respuesta 401 Unauthorized.
 */
public class CredencialesInvalidasException extends RuntimeException {

    public CredencialesInvalidasException(String mensaje) {
        super(mensaje);
    }
}
