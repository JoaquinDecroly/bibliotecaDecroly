package es.decroly.biblioteca.dto.Libro;

import jakarta.validation.constraints.*;

public record LibroDto(

        Long id,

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
        @Max(2026)
        int anioPublicacion,

        @Min(value = 1, message = "Debe haber al menos un ejemplar")
        int ejemplares,

        @NotNull(message = "La categoría es obligatoria")
        Long categoriaId
) {
}