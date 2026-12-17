package es.decroly.biblioteca.dto.Peticiones;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/**
 * Datos recibidos para crear o modificar un préstamo.
 */
public record PeticionCrearDto(

        @NotNull(message = "El libro es obligatorio")
        Long libroId,

        @NotBlank(message = "El nombre del socio asociado es obligatorio")
        @Size(min = 2, max = 100,
                message = "El nombre debe tener entre 2 y 100 caracteres")
        @Pattern(
                regexp = "^[\\p{L}\\p{M}][\\p{L}\\p{M} '-]*$",
                message = "El nombre del socio asociado solo puede contener letras, espacios, apóstrofes y guiones"
        )
        String nombreSocio

) {
}