
package es.decroly.biblioteca.domain;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Clase que representa un libro en el sistema de biblioteca.
 * Contiene información sobre el libro y su categoría.
 */
/**
 * Entidad JPA que representa una obra disponible en la biblioteca.
 *
 * <p>Mantiene los datos bibliográficos del libro, el número total de ejemplares,
 * los ejemplares disponibles y su relación con una categoría. Los cambios en
 * disponibilidad se realizan de forma coordinada con las operaciones de préstamo
 * y devolución.</p>
 *
 * @author Equipo de desarrollo de Biblioteca Decroly
 * @version 1.0
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "libros")
@Schema(description = "Libro de la biblioteca")
public class Libro {

    /** Identificador único del libro */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Schema(description = "Identificador del libro", example = "41")
    private Long id;

    /** ISBN del libro */
    @Column(nullable = false, unique = true, length = 13)
    @Schema(description = "ISBN de 13 cifras", example = "9788491050292")
    private String isbn;

    /** Título del libro */
    @Column(nullable = false)
    @Schema(description = "Título del libro",
            example = "Don Quijote de la Mancha")
    private String titulo;

    /** Autor del libro */
    @Column(nullable = false)
    @Schema(description = "Autor del libro",
            example = "Miguel de Cervantes")
    private String autor;

    /** Año de publicación del libro */
    @Column(name = "anio_publicacion", nullable = false)
    @Schema(description = "Año de publicación", example = "1605")
    private Integer anioPublicacion;

    /** Número total de ejemplares */
    @Column(nullable = false)
    @Schema(description = "Número total de ejemplares", example = "2")
    private int ejemplares;

    /** Número de ejemplares disponibles */
    @Column(nullable = false)
    @Schema(description = "Ejemplares disponibles para préstamo", example = "2")
    private int disponibles;

    /** Categoría a la que pertenece el libro */
    @ManyToOne
    @JoinColumn(name = "categoria_id", nullable = false)
    private Categoria categoria;

    /**
     * Constructor que crea un libro con ID y categoría especificados.
     *
     * @param nuevoId Identificador del libro
     * @param isbn ISBN del libro
     * @param titulo Título del libro
     * @param autor Autor del libro
     * @param anioPublicacion Año de publicación
     * @param categoria Categoría del libro
     */
    public Libro(Long nuevoId, String isbn, String titulo,
                 String autor, Integer anioPublicacion,
                 Categoria categoria) {
        this.id = nuevoId;
        this.isbn = isbn;
        this.titulo = titulo;
        this.autor = autor;
        this.anioPublicacion = anioPublicacion;
        this.ejemplares = 1;
        this.disponibles = 1;
        this.categoria = categoria;
    }
}
