package es.decroly.biblioteca.repositories;

import es.decroly.biblioteca.domain.Peticion;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface PeticionRepository extends JpaRepository<Peticion, Long> {
    List<Peticion> findByFechaDevolucionIsNull();
    List<Peticion> findPeticionsByFechaDevolucionPrevistaIsGreaterThanAndFechaDevolucion();
}
