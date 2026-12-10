package es.decroly.biblioteca.dto.Peticiones;

import java.time.LocalDate;

public record PeticionDto(

        Long id,
        Long libroId,
        String tituloLibro,
        String nombreSocio,
        LocalDate fechaPrestamo,
        LocalDate fechaDevolucionPrevista,
        LocalDate fechaDevolucion

) {
}