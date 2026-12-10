package es.decroly.biblioteca.anotations.devolucionPrevista;

import es.decroly.biblioteca.validators.FechaDevolucionPrevistaValidator;
import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.*;

@Documented
@Target(ElementType.TYPE)
@Retention(RetentionPolicy.RUNTIME)
@Constraint(validatedBy = FechaDevolucionPrevistaValidator.class)
public @interface FechaDevolucionPrevista {

    String message() default "Fecha de devolución prevista incorrecta";

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};
}