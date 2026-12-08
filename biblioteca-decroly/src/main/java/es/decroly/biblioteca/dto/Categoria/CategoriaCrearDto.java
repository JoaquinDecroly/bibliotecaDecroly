package es.decroly.biblioteca.dto.Categoria;

import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Null;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record CategoriaCrearDto(
        @NotBlank(message = "El nombre es obligatorio")
        @Size(min = 2, max = 50, message = "El nombre debe tener entre 2 y 50 caracteres")
        @Pattern(regexp = "^[\\p{L}\\p{M}][\\p{L}\\p{M} '-]*$",
                message = "El nombre solo puede contener letras, espacios, apóstrofes y guiones")
        String nombre,

        @Null(message = "La descripción es opcional")
        @Size(min = 2, max = 255, message = "La descripción debe tener entre 2 y 255 caracteres")
        String descripcion
) {
}
