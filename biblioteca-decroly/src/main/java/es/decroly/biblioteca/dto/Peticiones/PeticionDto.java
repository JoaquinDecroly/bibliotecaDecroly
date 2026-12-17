package es.decroly.biblioteca.dto.Peticiones;

import java.time.LocalDate;

/**
 * DTO utilizado para devolver la información de un préstamo.
 */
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