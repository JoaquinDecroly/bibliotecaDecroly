package es.decroly.biblioteca.dto.Libro;

import es.decroly.biblioteca.anotations.anioActual.AnioActual;
import jakarta.validation.constraints.*;

/**
 * Datos recibidos para crear o modificar un libro.
 */
public record LibroDto(
        @NotBlank(message = "El ISBN es obligatorio")
        @Pattern(regexp = "\\d{13}",
                message = "El ISBN debe tener 13 cifras")
        String isbn,

        @NotBlank(message = "El título es obligatorio")
        @Size(min = 3)
        String titulo,

        @NotBlank(message = "El autor es obligatorio")
        @Size(max = 50)
        String autor,

        @Min(1000)
        @AnioActual
        int anioPublicacion,

        @Min(value = 1, message = "Debe haber al menos un ejemplar")
        int ejemplares,

        @NotNull(message = "La categoría es obligatoria")
        Long categoriaId
) {
}