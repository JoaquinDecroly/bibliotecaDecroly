
package es.decroly.biblioteca.repositories;

import es.decroly.biblioteca.domain.Libro;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface LibroRepository extends JpaRepository<Libro, Long> {

    Libro findByCategoriaId(Long categoriaId);

    boolean existsByCategoriaId(Long categoriaId);

    boolean existsByIsbn(String isbn);

    boolean existsByIsbnAndIdNot(String isbn, Long id);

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
