
package es.decroly.biblioteca.repositories;

import es.decroly.biblioteca.domain.Libro;
import es.decroly.biblioteca.dto.Paginado.PaginaDto;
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

    PaginaDto<Libro> findByCategoria_Id(Long categoriaId);

    PaginaDto<Libro> findByAutorContainingIgnoreCase(
            String autor, Pageable pageable);

    PaginaDto<Libro> findLibroByDisponiblesGreaterThan(
            int disponibles, Pageable pageable);

    PaginaDto<Libro> findAllByCategoriaId(
            Long categoriaId, Pageable pageable);

    @Query("""
        SELECT l FROM Libro l
        WHERE LOWER(l.titulo) LIKE LOWER(CONCAT('%', :texto, '%'))
        OR LOWER(l.autor) LIKE LOWER(CONCAT('%', :texto, '%'))
    """)
    PaginaDto<Libro> findByTextoContainingIgnoreCase(
            @Param("texto") String texto, Pageable pageable);
}
