package es.decroly.biblioteca.dto.Categoria;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import org.hibernate.validator.constraints.UniqueElements;

/**
 * DTO (Data Transfer Object) para la creación y modificación de categorías.
 * Contiene los datos necesarios para crear o actualizar una categoría en el sistema.
 */
/**
 * DTO simple para representar los datos de una categoría.
 *
 * @param nombre nombre de la categoría
 * @param descripcion descripción de la categoría
 */
@Schema(description = "Datos para crear o modificar una categoría")
public record CategoriaDto(
        String nombre,
        String descripcion
){}
