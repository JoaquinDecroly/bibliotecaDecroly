package es.decroly.biblioteca.repositories;

import es.decroly.biblioteca.domain.Categoria;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CategoriaRepository extends JpaRepository<Categoria, Long> {
    Page<Categoria> findDistinctByNombreContainingIgnoreCaseOrDescripcionContainingIgnoreCase(
            String nombre, String descripcion, Pageable pageable);

    boolean existsByNombreIgnoreCaseAndIdNot(String nombre, Long id);
}
