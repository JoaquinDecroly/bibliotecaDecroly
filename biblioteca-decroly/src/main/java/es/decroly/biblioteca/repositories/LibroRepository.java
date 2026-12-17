
package es.decroly.biblioteca.repositories;

import es.decroly.biblioteca.domain.Libro;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

/**
 * Repositorio JPA para el acceso persistente a libros.
 *
 * <p>Incluye consultas por categoría, autor, disponibilidad, ISBN y coincidencias
 * de texto en título o autor. También permite comprobar restricciones de integridad
 * antes de modificar o eliminar registros.</p>
 *
 * @author Joaquín Ottonello
 * @version 1.0
 */
public interface LibroRepository extends JpaRepository<Libro, Long> {

    Libro findByCategoriaId(Long categoriaId);

    boolean existsByCategoriaId(Long categoriaId);

    boolean existsByIsbn(String isbn);

    boolean existsByIsbnAndIdNot(String isbn, Long id);

    List<Libro> findAllByCategoriaId(Long categoriaId);

    Page<Libro> findByCategoria_Id(Long categoriaId, Pageable pageable);

    Page<Libro> findByAutorContainingIgnoreCase(
            String autor, Pageable pageable);

    Page<Libro> findLibroByDisponiblesGreaterThan(
            int disponibles, Pageable pageable);

    Page<Libro> findAllByCategoriaId(
            Long categoriaId, Pageable pageable);

    @Query("""
        SELECT l FROM Libro l
        WHERE LOWER(l.titulo) LIKE LOWER(CONCAT('%', :texto, '%'))
        OR LOWER(l.autor) LIKE LOWER(CONCAT('%', :texto, '%'))
    """)
    Page<Libro> findByTextoContainingIgnoreCase(
            @Param("texto") String texto, Pageable pageable);
}
