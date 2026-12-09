package es.decroly.biblioteca.dto.Categoria;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import org.hibernate.validator.constraints.UniqueElements;

/**
 * DTO (Data Transfer Object) para la creación y modificación de categorías.
 * Contiene los datos necesarios para crear o actualizar una categoría en el sistema.
 */
@Schema(description = "Datos para crear o modificar una categoría")
public record CategoriaDto(
        @NotBlank(message = "El nombre es obligatorio")
        @NotNull(message = "El nombre no puede ser nulo")
        @Size(max = 50, message = "El nombre debe tener 50 caracteres como máximo")
        @Pattern(regexp = "^[\\p{L}\\p{M}][\\p{L}\\p{M} '-]*$",
                message = "El nombre solo puede contener letras, espacios, apóstrofes y guiones")
        @UniqueElements
        String nombre,

        @Size(max = 255, message = "La descripción es opcional y debe tener 255 caracteres como máximo")
        String descripcion
){}
