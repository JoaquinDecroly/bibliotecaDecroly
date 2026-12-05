package es.decroly.biblioteca.services.libro;

import es.decroly.biblioteca.domain.Libro;
import es.decroly.biblioteca.dto.Libro.LibroDto;
import es.decroly.biblioteca.exceptions.RecursoNoEncontradoException;
import es.decroly.biblioteca.repositories.LibroRepository;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class LibroServiceJpa implements LibroService {
    private final LibroRepository libroRepository;

    @Override
    public List<Libro> listarLibros() {
        return libroRepository.findAll();
    }

    @Override
    public Libro buscarPorId(Long id) {
        Libro l = libroRepository.findById(id)
                .orElse(null);

        if(l == null){
            throw new RecursoNoEncontradoException("No existe ese libro");
        }

        return l;
    }

    @Override
    public List<Libro> listarLibrosDisponibles() {
        return listarLibros().stream()
                .filter((libro -> libro.getDisponibles() > 0)).toList();
    }

    @Override
    public List<Libro> obtenerLibrosDeCategoria(Long id) {
        return listarLibros().stream().filter(l -> l.getCategoriaId() == id).toList();
    }

    @Override
    public Page<Libro> listarLibrosDeAutor(String autor, Pageable pageable) {
        return listarLibros().stream().filter(libro -> libro.getAutor().equalsIgnoreCase(autor)).toList();
    }

    @Override
    public Page<Libro> listarLibrosPorTexto(String texto, Pageable pageable) {
        return null;
    }

    @Override
    public Page<Libro> listarLibrosPorCategoriaId(Long categoriaId, Pageable pageable) {
        return null;
    }

    @Override
    public Page<Libro> listarTodos(Pageable pageable) {
        return null;
    }

    @Override
    public Libro crear(@Valid LibroDto libro) {
        Libro l = new Libro();
        l.setTitulo(libro.getTitulo());
        l.setAutor(libro.getAutor());
        l.setAnioPublicacion(libro.getAnioPublicacion());
        l.setCategoriaId(libro.getCategoriaId());
        l.setEjemplares(
                (int)(listarLibros().stream()
                        .filter(libro1 -> libro1.getAutor() == l.getAutor() && libro1.getIsbn() == libro.getIsbn())
                        .count())
        );

        l.setDisponibles(
                (int)(listarLibrosDisponibles().stream()
                        .filter(libro1 -> libro1.getIsbn().equals(libro.isbn()) && libro1.getAutor().equals(l.getAutor()))
                        .count())
        );

        return libroRepository.save(l);
    }

    @Override
    public Libro modificar(Long id, @Valid LibroDto libro) {
        Libro l = buscarPorId(id);
        l.setTitulo(libro.titulo());
        l.setAutor(libro.autor());
        return libroRepository.save(l);
    }

    @Override
    public void eliminar(Long id) {
        if(!libroRepository.existsById(id)){
            throw new RecursoNoEncontradoException("No existe el libro");
        }

        libroRepository.deleteById(id);
    }

}
