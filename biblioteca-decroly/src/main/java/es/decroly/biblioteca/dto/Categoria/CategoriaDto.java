package es.decroly.biblioteca.dto.Categoria;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * DTO (Data Transfer Object) para la creación y modificación de categorías.
 * Contiene los datos necesarios para crear o actualizar una categoría en el sistema.
 */
@Schema(description = "Datos para crear o modificar una categoría")
public record CategoriaDto(
     Long id,
     String nombre,
     String descripcion
){}
