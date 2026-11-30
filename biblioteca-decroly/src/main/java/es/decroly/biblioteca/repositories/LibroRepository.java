package es.decroly.biblioteca.repositories;

import es.decroly.biblioteca.domain.Libro;
import org.springframework.data.jpa.repository.JpaRepository;

public interface LibroRepository extends JpaRepository<Libro, Long> {
}
