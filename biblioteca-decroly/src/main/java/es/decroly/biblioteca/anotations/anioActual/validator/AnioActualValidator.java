package es.decroly.biblioteca.anotations.anioActual.validator;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import es.decroly.biblioteca.anotations.anioActual.AnioActual;

import java.time.LocalDate;

/**
 * Validador de la restricción de año de publicación.
 */
public class AnioActualValidator implements ConstraintValidator<AnioActual, Integer> {

    @Override
    public boolean isValid(Integer anio, ConstraintValidatorContext context) {

        if (anio == null) {
            return true;
        }

        return anio <= LocalDate.now().getYear();
    }
}