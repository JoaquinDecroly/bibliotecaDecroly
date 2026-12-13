package es.decroly.biblioteca.anotations.devolucionPrevista;

import es.decroly.biblioteca.anotations.devolucionPrevista.validator.FechaDevolucionPrevistaValidator;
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