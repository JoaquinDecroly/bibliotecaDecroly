package es.decroly.biblioteca.exceptions;

/**
 * Indica que no existe el recurso solicitado.
 */
public class RecursoNoEncontradoException extends RuntimeException {

    public RecursoNoEncontradoException(String mensaje) {
        super(mensaje);
    }
}
