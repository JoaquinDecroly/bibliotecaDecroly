package es.decroly.biblioteca.dto.Libro;

import jakarta.annotation.Nullable;
import jakarta.persistence.Id;
import jakarta.validation.constraints.*;
import org.hibernate.validator.constraints.UniqueElements;

/**
 * DTO para representar un libro con préstamo vencido.
 */
public record LibroVencido(
        @Id
        @NotNull
        Long id,

        @NotBlank
        @Size(min = 3)
        @Pattern(regexp = "^[\\p{L}\\p{M}][\\p{L}\\p{M} '-]*$",
                message = "El titulo del libro solo puede contener letras, espacios, apóstrofes y guiones")
        String titulo,

        @NotBlank
        @Pattern(regexp = "^[\\p{L}\\p{M}][\\p{L}\\p{M} '-]*$",
                message = "El nombre del autor solo puede contener letras, espacios, apóstrofes y guiones")
        @Size(max = 50)
        String autor,

        @Nullable
        @Min(1)
        Long diasVencido
) {
}
