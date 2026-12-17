
package es.decroly.biblioteca.repositories;

import es.decroly.biblioteca.domain.Libro;
import es.decroly.biblioteca.domain.Peticion;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;

/**
 * Repositorio JPA para el acceso persistente a préstamos.
 *
 * <p>Incluye consultas de préstamos activos y vencidos, conteos por libro y socio,
 * y obtención paginada de libros activos asociados a un socio.</p>
 *
 * @author Equipo de desarrollo de Biblioteca Decroly
 * @version 1.0
 */
public interface PeticionRepository extends JpaRepository<Peticion, Long> {

    Page<Peticion> findByFechaDevolucionIsNull(Pageable pageable);

    @Query("""
        SELECT p
        FROM Peticion p
        WHERE p.fechaDevolucion IS NULL
        AND p.fechaDevolucionPrevista < :fecha
    """)
    Page<Peticion> findPeticionesVencidas(
            @Param("fecha") LocalDate fecha, Pageable pageable);

    @Query("""
        SELECT COUNT(p)
        FROM Peticion p
        WHERE p.libro.id = :libroId
        AND p.fechaDevolucion IS NULL
    """)
    int contarPrestamosActivosPorLibro(
            @Param("libroId") Long libroId);

    int countByNombreSocioIgnoreCaseAndFechaDevolucionIsNull(
            String nombreSocio);

    @Query(
            value = """
                SELECT DISTINCT p.libro
                FROM Peticion p
                WHERE p.fechaDevolucion IS NULL
                AND LOWER(p.nombreSocio) LIKE LOWER(CONCAT('%', :texto, '%'))
                """,
            countQuery = """
                SELECT COUNT(DISTINCT p.libro.id)
                FROM Peticion p
                WHERE p.fechaDevolucion IS NULL
                AND LOWER(p.nombreSocio) LIKE LOWER(CONCAT('%', :texto, '%'))
                """
    )
    Page<Libro> librosActivosPorSocio(@Param("texto") String texto, Pageable pageable);
}
