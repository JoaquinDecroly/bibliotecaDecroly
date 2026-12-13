package es.decroly.biblioteca.dto.Libro;

import es.decroly.biblioteca.anotations.anioActual.AnioActual;
import jakarta.validation.constraints.*;
import lombok.Builder;
import lombok.Data;
import org.hibernate.type.descriptor.jdbc.LocalDateJdbcType;
import org.hibernate.validator.constraints.ISBN;
import org.hibernate.validator.constraints.UniqueElements;

import java.time.LocalDate;

public record LibroCrearDto(
        @NotBlank
//        @ISBN
        @Pattern(regexp = "\\d{13}")
        String isbn,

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

        @Min(value = 1000, message = "El año debe ser como mínimo 1000")
        @AnioActual
        int anioPublicacion,

        @Min(value = 1, message = "Debe haber al menos un ejemplar")
        int ejemplares,


        @NotNull
        Long categoriaId

) {
}
