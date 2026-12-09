package es.decroly.biblioteca.repositories;

import es.decroly.biblioteca.domain.Peticion;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;

public interface PeticionRepository extends JpaRepository<Peticion, Long> {
    Page<Peticion> findByFechaDevolucionIsNull(Pageable pageable);
    Page<Peticion> findByFechaDevolucionPrevistaBeforeAndFechaDevolucionIsNull(LocalDate fecha, Pageable pageable);
}
