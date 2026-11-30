package es.decroly.biblioteca.domain;

import es.decroly.biblioteca.anotations.FechaDevolucionPrevista;
import jakarta.persistence.Transient;

import java.time.LocalDate;

public class Peticion {

    @Transient
    @FechaDevolucionPrevista
    public LocalDate getFechaDevolucionPrevista() {
        if (fechaPrestamo == null || biblioteca == null) {
            return null;
        }

        return fechaPrestamo.plusDays(biblioteca.getDiasPrestamo());
    }
}
