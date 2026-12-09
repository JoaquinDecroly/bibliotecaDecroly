package es.decroly.biblioteca.dto.Peticiones;

import es.decroly.biblioteca.anotations.FechaDevolucionPrevista;
import es.decroly.biblioteca.domain.Libro;
import jakarta.annotation.Nullable;
import jakarta.persistence.ManyToOne;
import jakarta.validation.constraints.*;
import org.hibernate.validator.constraints.UniqueElements;

import java.time.LocalDate;

public record PeticionCrearDto(
        @ManyToOne
        @UniqueElements
        @NotBlank
        Libro libroId,

        @NotBlank(message = "El nombre del socio asociado es obligatorio")
        @Size(min = 2, max = 100, message = "El nombre debe tener entre 2 y 100 caracteres")
        @Pattern(regexp = "^[\\p{L}\\p{M}][\\p{L}\\p{M} '-]*$",
                message = "El nombre del socio asociado solo puede contener letras, espacios, apóstrofes y guiones")
        String nombreSocio,

        @NotNull
        @PastOrPresent
        LocalDate fechaPrestamo,


        @FutureOrPresent
        @FechaDevolucionPrevista
        LocalDate fechaDevolucionPrevista,

        @Nullable
        @FutureOrPresent
        LocalDate fechaDevolucion
) {
}
