package es.decroly.biblioteca.exceptions;

/**
 * Indica que la operación entra en conflicto con los datos existentes.
 */
public class ConflictoException extends RuntimeException {

    public ConflictoException(String mensaje) {
        super(mensaje);
    }
}
