
package es.decroly.biblioteca.repositories;

import es.decroly.biblioteca.domain.Categoria;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * Repositorio JPA para el acceso persistente a categorías.
 *
 * <p>Proporciona operaciones CRUD heredadas y consultas derivadas por nombre,
 * descripción y existencia de nombres únicos, sin distinguir mayúsculas y
 * minúsculas cuando corresponde.</p>
 *
 * @author Equipo de desarrollo de Biblioteca Decroly
 * @version 1.0
 */
public interface CategoriaRepository extends JpaRepository<Categoria, Long> {

    Page<Categoria> findDistinctByNombreContainingIgnoreCaseOrDescripcionContainingIgnoreCase(
            String nombre, String descripcion, Pageable pageable);

    boolean existsByNombreIgnoreCase(String nombre);

    boolean existsByNombreIgnoreCaseAndIdNot(String nombre, Long id);
}
