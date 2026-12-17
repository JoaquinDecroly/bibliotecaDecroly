package es.decroly.biblioteca.exceptions;

/**
 * Indica un error producido por un servicio externo.
 */
public class ServicioExternoException extends RuntimeException {

    public ServicioExternoException(String mensaje) {
        super(mensaje);
    }
}
