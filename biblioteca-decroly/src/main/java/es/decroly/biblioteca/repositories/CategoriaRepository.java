package es.decroly.biblioteca.repositories;

import es.decroly.biblioteca.domain.Categoria;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CategoriaRepository extends JpaRepository<Categoria, Long> {
    Categoria findDistinctByNombreContainingIgnoreCaseOrDescripcionContainingIgnoreCase(String texto);
}
