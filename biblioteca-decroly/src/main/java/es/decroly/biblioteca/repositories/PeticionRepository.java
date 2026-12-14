
package es.decroly.biblioteca.repositories;

import es.decroly.biblioteca.domain.Libro;
import es.decroly.biblioteca.domain.Peticion;
import es.decroly.biblioteca.dto.Paginado.PaginaDto;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;

public interface PeticionRepository extends JpaRepository<Peticion, Long> {

    // Préstamos activos
    PaginaDto<Peticion> findByFechaDevolucionIsNull(Pageable pageable);

    // Préstamos vencidos
    @Query("""
        SELECT p
        FROM Peticion p
        WHERE p.fechaDevolucion IS NULL
        AND p.fechaDevolucionPrevista < :fecha
    """)
    PaginaDto<Peticion> findPeticionesVencidas(
            @Param("fecha") LocalDate fecha, Pageable pageable);

    // Contar préstamos activos de un libro
    @Query("""
        SELECT COUNT(p)
        FROM Peticion p
        WHERE p.libro.id = :libroId
        AND p.fechaDevolucion IS NULL
    """)
    int contarPrestamosActivosPorLibro(
            @Param("libroId") Long libroId);

    // Contar préstamos activos de un socio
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
    PaginaDto<Libro> librosActivosPorSocio(@Param("texto") String texto, Pageable pageable);
}
