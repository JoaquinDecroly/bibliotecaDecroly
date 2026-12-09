
package es.decroly.biblioteca.domain;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.validator.constraints.UniqueElements;

/**
 * Clase que representa una categoría de libros en el sistema de biblioteca.
 * Las categorías permiten clasificar y organizar los libros por temas o géneros.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "categorias")
@Schema(description = "Categoría de libros")
public class Categoria {

    /** Identificador único de la categoría */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Schema(description = "Identificador de la categoría", example = "16")
    private Long id;

    /** Nombre de la categoría */
    @Column(nullable = false, unique = true, length = 50)
    @UniqueElements
    @Schema(description = "Nombre de la categoría", example = "Literatura clásica")
    private String nombre;

    /** Descripción detallada de la categoría */
    @Column(length = 255)
    @Schema(description = "Descripción de la categoría",
            example = "Categoría de libros de literatura clásica")
    private String descripcion;

    /**
     * Constructor que crea una categoría sin ID.
     *
     * @param nombre Nombre de la categoría
     * @param descripcion Descripción de la categoría
     */
    public Categoria(String nombre, String descripcion) {
        this.nombre = nombre;
        this.descripcion = descripcion;
    }
}
