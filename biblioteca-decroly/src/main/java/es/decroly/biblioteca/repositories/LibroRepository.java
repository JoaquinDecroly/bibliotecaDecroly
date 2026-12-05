package es.decroly.biblioteca.repositories;

import es.decroly.biblioteca.domain.Libro;
import es.decroly.biblioteca.dto.Categoria.CategoriaDto;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface LibroRepository extends JpaRepository<Libro, Long> {
    Libro findByCategoriaId1(Long categoriaId);

    List<Libro> findByCategoriaId2(Long categoriaId);

    Page<Libro> findByAutorContainingIgnoreCase(String autor, Pageable pageable);

    Page<Libro> findDisponibles(String texto, Pageable pageable);

    Page<Libro> findByCategoriaContaining(CategoriaDto categoriaId, Pageable pageable);

    @Query("SELECT L.TITULO, L.AUTOR FROM LIBROS L LIKE %TEXTO%")
    Libro findByTextoContainingIgnoreCase(String texto);

    @Query("SELECT L.id, L.titulo, L.autor, DATEDIFF(CURDATE(), L.fechaDevolucionPrevista) FROM LIBROS L WHERE L.fechaDevolucion IS NULL AND L.fechaDevolucionPrevista < CURDATE()")
    Page<Object[]> findLibrosVencidosConDias(Pageable pageable);
}