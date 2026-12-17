package es.decroly.biblioteca.exceptions.globalHandler;

import es.decroly.biblioteca.exceptions.ConflictoException;
import es.decroly.biblioteca.exceptions.PeticionIncorrectaException;
import es.decroly.biblioteca.exceptions.RecursoNoEncontradoException;
import es.decroly.biblioteca.exceptions.ServicioExternoException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Manejador global de excepciones para la aplicación.
 * Anotado con @RestControllerAdvice para interceptar excepciones en todos los controladores REST.
 * Convierte las excepciones personalizadas en respuestas HTTP con formato ProblemDetail (RFC 7807).
 */
@RestControllerAdvice
    public class GlobalErrorHandler {

//    /**
//     * Maneja las excepciones de tipo NotFoundException.
//     * Devuelve un ProblemDetail con estado HTTP 404 Not Found.
//     *
//     * @param e Excepción de recurso no encontrado
//     * @return ProblemDetail con el detalle del error
//     */
//    //----HANDLER ERROR RECURSO NO ENCONTRADO----
//    @ExceptionHandler(NotFoundException.class)
//        public ProblemDetail notFound(NotFoundException e){
//            ProblemDetail problem = ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, e.getMessage());
//                problem.setTitle("Recurso no encontrado");
//            return problem;
//        }
//
//    /**
//     * Maneja las excepciones de tipo BadRequestException.
//     * Devuelve un ProblemDetail con estado HTTP 400 Bad Request.
//     *
//     * @param e Excepción de petición incorrecta
//     * @return ProblemDetail con el detalle del error
//     */
//    //-----HANDLER ERROR MALA PETICIÓN------
//    @ExceptionHandler(BadRequestException.class)
//        public ProblemDetail badRequest(BadRequestException e){
//            ProblemDetail problem = ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, e.getMessage());
//                problem.setTitle("Petición errónea");
//            return problem;
//        }

    @ExceptionHandler(RecursoNoEncontradoException.class)
    public ProblemDetail noEncontrado(RecursoNoEncontradoException ex) {
        ProblemDetail problema = ProblemDetail.forStatusAndDetail(
                HttpStatus.NOT_FOUND, ex.getMessage());
        problema.setTitle("Recurso no encontrado");
        return problema;
    }

    @ExceptionHandler(PeticionIncorrectaException.class)
    public ProblemDetail incorrecta(PeticionIncorrectaException ex) {
        ProblemDetail problema = ProblemDetail.forStatusAndDetail(
                HttpStatus.BAD_REQUEST, ex.getMessage());
        problema.setTitle("Peticion incorrecta");
        return problema;
    }

    @ExceptionHandler(ServicioExternoException.class)
    public ProblemDetail servicioExterno(ServicioExternoException ex) {
        ProblemDetail problema = ProblemDetail.forStatusAndDetail(
                HttpStatus.SERVICE_UNAVAILABLE, ex.getMessage());
        problema.setTitle("Servicio externo no disponible");
        return problema;
    }

    @ExceptionHandler(ConflictoException.class)
    public ProblemDetail conflicto(ConflictoException ex) {
        ProblemDetail problema = ProblemDetail.forStatusAndDetail(
                HttpStatus.CONFLICT, ex.getMessage());
        problema.setTitle("Conflicto con los datos");
        return problema;
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ProblemDetail integridad(DataIntegrityViolationException ex) {
        ProblemDetail problema = ProblemDetail.forStatusAndDetail(
                HttpStatus.CONFLICT,
                "La operacion no respeta las reglas de los datos guardados");
        problema.setTitle("Conflicto con los datos");
        return problema;
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ProblemDetail datosNoValidos(MethodArgumentNotValidException ex) {
        ProblemDetail problema = ProblemDetail.forStatusAndDetail(
                HttpStatus.BAD_REQUEST, "Hay datos no validos en la peticion");
        problema.setTitle("Datos no validos");

        Map<String, String> errores = new LinkedHashMap<>();
        for (FieldError error : ex.getBindingResult().getFieldErrors()) {
            errores.put(error.getField(), error.getDefaultMessage());
        }
        problema.setProperty("errores", errores);
        return problema;
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ProblemDetail handleDataIntegrityViolation(
            DataIntegrityViolationException ex) {
        ProblemDetail problema = ProblemDetail.forStatusAndDetail(
                HttpStatus.CONFLICT,
                "La operación no se puede realizar porque incumple una restricción de integridad."
        );
        problema.setTitle("Conflicto de integridad");
        return problema;
    }
}
