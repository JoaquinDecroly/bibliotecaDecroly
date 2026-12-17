package es.decroly.biblioteca.exceptions;

/**
 * Indica que los datos o parámetros de una petición no son válidos.
 */
public class PeticionIncorrectaException extends RuntimeException {

    public PeticionIncorrectaException(String mensaje) {
        super(mensaje);
    }
}
