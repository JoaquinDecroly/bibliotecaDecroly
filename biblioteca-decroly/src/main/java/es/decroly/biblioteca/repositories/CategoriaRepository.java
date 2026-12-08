package es.decroly.biblioteca.repositories;

import es.decroly.biblioteca.domain.Categoria;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CategoriaRepository extends JpaRepository<Categoria, Long> {
    List<Categoria> findDistinctByNombreContainingIgnoreCaseOrDescripcionContainingIgnoreCase(
            String nombre, String descripcion);

    boolean existsByNombreIgnoreCaseAndIdNot(String nombre, Long id);
}
