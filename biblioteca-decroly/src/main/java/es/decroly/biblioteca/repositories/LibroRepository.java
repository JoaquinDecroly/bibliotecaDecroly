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

    List<Libro> findByCategoria_Id(Long categoriaId);

    Page<Libro> findByAutorContainingIgnoreCase(String autor, Pageable pageable);

    Page<Libro> findLibrosByDisponibles(int disponibles, Pageable pageable);

    Page<Libro> findAllByCategoriaId(Long categoriaId, Pageable pageable);

    @Query("SELECT l FROM Libro l WHERE " +
            "LOWER(l.titulo) LIKE LOWER(CONCAT('%', :texto, '%')) OR " +
            "LOWER(l.autor) LIKE LOWER(CONCAT('%', :texto, '%'))")
    Page<Libro> findByTextoContainingIgnoreCase(@Param("texto") String texto, Pageable pageable);

    @Query("SELECT p.id, p.libro.id, p.libro.titulo, " +
            "FUNCTION('DATEDIFF', CURRENT_DATE, p.fechaDevolucionPrevista) " +
            "FROM Peticion p " +
            "WHERE p.fechaDevolucion IS NULL " +
            "AND p.fechaDevolucionPrevista < CURRENT_DATE")
    Page<Libro> findPeticionesVencidas(Pageable pageable);

    @Query("""
    SELECT COUNT(p)
    FROM Peticion p
    WHERE p.libro.id = :libroId
    AND p.fechaDevolucion IS NULL
""")
    int contarPrestamosActivosPorLibro(Long libroId);

    @Query("""
    SELECT COUNT(p)
    FROM Peticion p
    WHERE p.libro.isbn = :isbn
    AND p.fechaDevolucion IS NULL
""")
    int contarPrestamosActivosPorLibroIsbn(String isbn);


}