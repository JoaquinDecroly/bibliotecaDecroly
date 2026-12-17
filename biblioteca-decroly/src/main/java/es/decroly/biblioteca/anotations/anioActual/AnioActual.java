package es.decroly.biblioteca.anotations.anioActual;

import es.decroly.biblioteca.anotations.anioActual.validator.AnioActualValidator;
import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.*;

/**
 * Valida que un año no sea posterior al año actual.
 */
@Documented
@Constraint(validatedBy = AnioActualValidator.class)
@Target({ElementType.FIELD, ElementType.PARAMETER, ElementType.RECORD_COMPONENT})
@Retention(RetentionPolicy.RUNTIME)
public @interface AnioActual {

    String message() default "El año no puede ser superior al año actual";

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};
}