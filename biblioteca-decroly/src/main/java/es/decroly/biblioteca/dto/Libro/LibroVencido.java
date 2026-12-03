package es.decroly.biblioteca.dto.Libro;

public record LibroVencido(
        Long id,
        String titulo,
        String autor,
        Long diasVencido
) {
}
