package es.decroly.biblioteca.dto.Libro;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.persistence.Id;
import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.validator.constraints.ISBN;
import org.hibernate.validator.constraints.UniqueElements;

import java.time.LocalDate;

/**
 * DTO (Data Transfer Object) para la creación y modificación de libros.
 * Contiene los datos necesarios para crear o actualizar un libro en el sistema.
 * No incluye el id ni los disponibles: los controla el servicio.
 */

@Schema(description = "Datos para crear o modificar un libro")
public record LibroDto(
        Long id,
        String isbn,
        String titulo,
        String autor,
        int anioPublicacion,
        int ejemplares,
        Long categoriaId){
}