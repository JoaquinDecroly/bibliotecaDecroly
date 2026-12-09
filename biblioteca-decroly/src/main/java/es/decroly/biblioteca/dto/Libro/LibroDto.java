package es.decroly.biblioteca.dto.Libro;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.persistence.Id;
import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.validator.constraints.ISBN;
import org.hibernate.validator.constraints.UniqueElements;

import java.time.LocalDate;

/**
 * DTO (Data Transfer Object) para la creación y modificación de libros.
 * Contiene los datos necesarios para crear o actualizar un libro en el sistema.
 * No incluye el id ni los disponibles: los controla el servicio.
 */

@Schema(description = "Datos para crear o modificar un libro")
public record LibroDto(
        @Id
        @NotNull
        Long id,

        @NotBlank
        @UniqueElements
        @ISBN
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
        @Max(value = 2026, message = "El año no puede ser superior al año actual")
        int anioPublicacion,

        @Min(1)
        int ejemplares,

        @NotBlank
        Long categoriaId){
}