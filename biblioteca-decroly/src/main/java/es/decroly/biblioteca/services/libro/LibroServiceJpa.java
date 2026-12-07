package es.decroly.biblioteca.services.libro;

import es.decroly.biblioteca.domain.Libro;
import es.decroly.biblioteca.domain.Peticion;
import es.decroly.biblioteca.dto.Libro.LibroDto;
import es.decroly.biblioteca.exceptions.RecursoNoEncontradoException;
import es.decroly.biblioteca.repositories.LibroRepository;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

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
    public Page<Libro> obtenerLibrosDeCategoria(Long id, Pageable pageable) {
        return libroRepository.findAllByCategoriaId(id, pageable);
    }

    @Override
    public Page<Libro> listarLibrosDeAutor(String autor, Pageable pageable) {
        return libroRepository.findByAutorContainingIgnoreCase(autor, pageable);
    }

    @Override
    public Page<Libro> listarLibrosPorTexto(String texto, Pageable pageable) {
        return null;
    }

    @Override
    public Page<Libro> listarLibrosPorCategoriaId(Long categoriaId, Pageable pageable) {
        return libroRepository.findAllByCategoriaId(categoriaId, pageable);
    }

    @Override
    public Page<Libro> listarTodos(Pageable pageable) {
        return libroRepository.findAll(pageable);
    }

    @Override
    public Libro crear(@Valid LibroDto libro) {
        Libro l = new Libro();
        l.setTitulo(libro.titulo());
        l.setAutor(libro.autor());
        l.setAnioPublicacion(libro.anioPublicacion());
        l.getCategoria().setId(libro.categoriaId());
        l.setEjemplares(
                (int)(listarLibros().stream()
                        .filter(libro1 -> libro1.getAutor().equalsIgnoreCase(libro.autor()) && libro1.getIsbn().equals(libro.isbn()))
                        .count())
        );

        l.setDisponibles(
                (int)(listarLibrosDisponibles().stream()
                        .filter(libro1 -> libro1.getIsbn().equals(libro.isbn()) && libro1.getAutor().equalsIgnoreCase(l.getAutor()))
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

        int l = (-1);
        Libro l1 = null;

        for(Libro lE : libroRepository.findAll()){
            if(lE != null){
                l = lE.getEjemplares();
                l1 = lE;
            }
        }

        if(l != (-1)){
            Libro finalL = l1;
            Optional<Libro> lEx = libroRepository.findAll().stream().filter((libro -> libro.getId() == finalL.getId())).findFirst();
            
            if(lEx.isPresent()){
                l1.setEjemplares(lEx.get().getEjemplares() - 1);
            }
        }

        libroRepository.deleteById(id);
    }

}
