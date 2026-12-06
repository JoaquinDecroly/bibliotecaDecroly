package es.decroly.biblioteca.dto.Categoria;

import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record CategoriaCrearDto(
        @NotBlank(message = "El nombre es obligatorio")
        @Size(min = 2, max = 100, message = "El nombre debe tener entre 2 y 100 caracteres")
        @Pattern(regexp = "^[\\p{L}\\p{M}][\\p{L}\\p{M} '-]*$",
                message = "El nombre solo puede contener letras, espacios, apóstrofes y guiones")
        String nombre,

        @NotBlank(message = "La descripción es obligatorio")
        @Size(min = 2, message = "La descripción debe tener al menos 2 caracteres")
        String descripcion
) {
}
