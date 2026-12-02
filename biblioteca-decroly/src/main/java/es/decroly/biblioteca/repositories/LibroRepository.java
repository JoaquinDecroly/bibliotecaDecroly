package es.decroly.biblioteca.repositories;

import es.decroly.biblioteca.domain.Libro;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface LibroRepository extends JpaRepository<Libro, Long> {
    Libro findByCategoriaId1(Long categoriaId);
    List<Libro> findByCategoriaId2(Long categoriaId);
}
