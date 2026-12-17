package es.decroly.biblioteca.dto.Libro;

/**
 * DTO utilizado para devolver datos de un libro.
 */
public record LibroRespuestaDto(
        Long id,
        String isbn,
        String titulo,
        String autor,
        Integer anioPublicacion,
        int ejemplares,
        int disponibles,
        Long categoriaId
) {
}