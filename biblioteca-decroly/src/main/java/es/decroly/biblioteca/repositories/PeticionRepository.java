package es.decroly.biblioteca.repositories;

import es.decroly.biblioteca.domain.Peticion;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PeticionRepository extends JpaRepository<Peticion, Long> {
}
