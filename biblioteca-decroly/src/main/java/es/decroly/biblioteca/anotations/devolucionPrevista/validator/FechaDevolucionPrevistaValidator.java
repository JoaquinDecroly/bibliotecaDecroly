package es.decroly.biblioteca.anotations.devolucionPrevista.validator;

import es.decroly.biblioteca.anotations.devolucionPrevista.FechaDevolucionPrevista;
import es.decroly.biblioteca.dto.Peticiones.PeticionDto;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import org.springframework.beans.factory.annotation.Value;

import java.time.LocalDate;

/**
 * Validador de fechas de devolución previstas.
 */
public class FechaDevolucionPrevistaValidator
        implements ConstraintValidator<FechaDevolucionPrevista, PeticionDto> {

    @Value("${biblioteca.dias-prestamo}")
    private int diasPrestamo;

    @Override
    public boolean isValid(
            PeticionDto peticion,
            ConstraintValidatorContext context) {

        if (peticion == null
                || peticion.fechaPrestamo() == null
                || peticion.fechaDevolucionPrevista() == null) {
            return true;
        }

        LocalDate fechaEsperada =
                peticion.fechaPrestamo().plusDays(diasPrestamo);

        return fechaEsperada.equals(peticion.fechaDevolucionPrevista());
    }
}