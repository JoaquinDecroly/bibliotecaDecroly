package es.decroly.biblioteca.dto.Libro;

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