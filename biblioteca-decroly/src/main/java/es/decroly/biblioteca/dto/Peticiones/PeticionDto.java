package es.decroly.biblioteca.dto.Peticiones;

import es.decroly.biblioteca.domain.Libro;

import java.time.LocalDate;

public record PeticionDto(
    Long id,
    Libro libro,
    String nombreSocio,
    LocalDate fechaPrestamo,
    LocalDate fechaDevolucionPrevista,
    LocalDate fechaDevolucion
){
}
