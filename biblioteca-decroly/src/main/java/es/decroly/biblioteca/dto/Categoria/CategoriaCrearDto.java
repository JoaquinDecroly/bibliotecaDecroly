package es.decroly.biblioteca.dto.Categoria;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.validation.constraints.*;
import org.hibernate.validator.constraints.UniqueElements;

/**
 * Datos recibidos para crear o modificar una categoría.
 *
 * @param nombre nombre de la categoría
 * @param descripcion descripción opcional
 */
public record CategoriaCrearDto(
        @NotBlank(message = "El nombre es obligatorio")
        @Size(max = 50, message = "El nombre debe tener 50 caracteres como máximo")
        @Pattern(regexp = "^[\\p{L}\\p{M}][\\p{L}\\p{M} '-]*$",
                message = "El nombre solo puede contener letras, espacios, apóstrofes y guiones")

        String nombre,

        @Size(max = 255, message = "La descripción es opcional y debe tener 255 caracteres como máximo")
        String descripcion
) {
}
