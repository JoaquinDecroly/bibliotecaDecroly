package es.decroly.biblioteca.services.libro;

import es.decroly.biblioteca.domain.Categoria;
import es.decroly.biblioteca.domain.Libro;
import es.decroly.biblioteca.domain.Peticion;
import es.decroly.biblioteca.dto.Libro.LibroCrearDto;
import es.decroly.biblioteca.dto.Libro.LibroDto;
import es.decroly.biblioteca.exceptions.ConflictoException;
import es.decroly.biblioteca.exceptions.RecursoNoEncontradoException;
import es.decroly.biblioteca.repositories.CategoriaRepository;
import es.decroly.biblioteca.repositories.LibroRepository;
import es.decroly.biblioteca.repositories.PeticionRepository;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
public class LibroServiceJpa implements LibroService {
    private final LibroRepository libroRepository;
    private final CategoriaRepository categoriaRepository;
    private final PeticionRepository peticionRepository;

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
    public boolean existeISBN(String isbn, Long id) {
        return libroRepository.existsByIsbn(isbn);
    }

    @Override
    public Page<Libro> buscarTextoCoincidenteAutorOtitulo(String texto, Pageable pageable){
        return libroRepository.findByTextoContainingIgnoreCase(texto, pageable);
    }

    @Override
    public int prestamosActivos(Long id) {
        return peticionRepository.contarPrestamosActivosPorLibro(id);
    }

    @Override
    public Page<Libro> listarLibrosDisponibles(int disponibles, Pageable pageable) {
        return libroRepository.findLibroByDisponiblesGreaterThan(disponibles, pageable);
    }

    @Override
    public Page<Libro> obtenerLibrosDeCategoria(Long id, Pageable pageable) {

        categoriaRepository.findById(id)
                .orElseThrow(() ->
                        new RecursoNoEncontradoException("No existe esa categoría"));

        return libroRepository.findAllByCategoriaId(id, pageable);
    }

    @Override
    public Page<Libro> listarLibrosDeAutor(String autor, Pageable pageable) {
        return libroRepository.findByAutorContainingIgnoreCase(autor, pageable);
    }

    @Override
    public Page<Libro> listarLibrosPorTexto(String texto, Pageable pageable) {
        return libroRepository.findByTextoContainingIgnoreCase(texto, pageable);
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
    public Page<Peticion> listarLibrosVencidos(Pageable pageable) {
        return peticionRepository.findPeticionesVencidas(LocalDate.now(), pageable);
    }

//    @Override
//    public Libro crear(@Valid LibroCrearDto libro) {
//
//        // Comprobar ISBN repetido
//        if (libroRepository.existsByIsbn(libro.isbn())) {
//            throw new ConflictoException("Ya existe un libro con ese ISBN");
//        }
//
//        // Buscar categoría
//        Categoria categoria = categoriaRepository.findById(libro.categoriaId())
//                .orElseThrow(() ->
//                        new RecursoNoEncontradoException("No existe esa categoría"));
//
//        Libro l = new Libro();
//        l.setIsbn(libro.isbn());
//        l.setTitulo(libro.titulo());
//        l.setAutor(libro.autor());
//        l.setAnioPublicacion(libro.anioPublicacion());
//        l.getCategoria().setId(libro.categoriaId());
//        l.setEjemplares((int) (listarLibros().stream().filter((p)-> p.getTitulo() == libro.titulo()).count()));
//
//        int prestamosActivos = peticionRepository.contarPrestamosActivosPorLibro(l.getId());
//        int ejemplares = ((int) (listarLibros().stream().filter((p)-> p.getTitulo() == libro.titulo()).count()));
//
//        // No podemos reducir los ejemplares por debajo de los préstamos activos
//        if (ejemplares < prestamosActivos) {
//            throw new ConflictoException("No se pueden reducir los ejemplares por debajo de los préstamos activos");
//        }
//
//        l.setDisponibles( ejemplares - prestamosActivos);
//
//        if (libroRepository.existsByIsbn(libro.isbn())) {
//            throw new ConflictoException("Ya existe un libro con ese ISBN");
//
//        }else{
//            return libroRepository.save(l);
//        }
//    }

    @Override
    public Libro crear(@Valid LibroCrearDto libro) {

        // Comprobar ISBN repetido
        if (libroRepository.existsByIsbn(libro.isbn())) {
            throw new ConflictoException("Ya existe un libro con ese ISBN");
        }

        // Buscar categoría
        Categoria categoria = categoriaRepository.findById(libro.categoriaId())
                .orElseThrow(() ->
                        new RecursoNoEncontradoException("No existe esa categoría"));

        // Crear libro
        Libro l = new Libro();

        l.setIsbn(libro.isbn());
        l.setTitulo(libro.titulo());
        l.setAutor(libro.autor());
        l.setAnioPublicacion(libro.anioPublicacion());
        l.setCategoria(categoria);

        // Los disponibles inicialmente son iguales a los ejemplares
        l.setEjemplares(libro.ejemplares());
        l.setDisponibles(libro.ejemplares());

        return libroRepository.save(l);
    }

//    @Override
//    public Libro modificar(Long id, @Valid LibroDto libro) {
//
//        // Buscamos el libro que queremos modificar
//        Libro l = buscarPorId(id);
//
//        // Comprobamos cuántos préstamos activos tiene este libro
//        int prestamosActivos = peticionRepository.contarPrestamosActivosPorLibro(id);
//
//        // No podemos reducir los ejemplares por debajo de los préstamos activos
//        if (libro.ejemplares() < prestamosActivos) {
//            throw new ConflictoException("No se pueden reducir los ejemplares por debajo de los préstamos activos");
//        }
//
//        // Modificamos los datos
//        l.setTitulo(libro.titulo());
//        l.setAutor(libro.autor());
//        l.setIsbn(libro.isbn());
//        l.setAnioPublicacion(libro.anioPublicacion());
//        
//        Categoria categoria = categoriaRepository.findById(libro.categoriaId())
//                .orElseThrow(() -> new RecursoNoEncontradoException("Categoría no encontrada"));
//
//        l.setCategoria(categoria);
//        l.setEjemplares(libro.ejemplares());
//
//        // Recalculamos los ejemplares disponibles
//        l.setDisponibles(libro.ejemplares() - prestamosActivos);
//
//        return libroRepository.save(l);
//    }

    @Override
    public Libro modificar(Long id, @Valid LibroDto libro) {

        // Buscar libro
        Libro l = buscarPorId(id);

        // Comprobar ISBN repetido en otro libro
        if (libroRepository.existsByIsbnAndIdNot(libro.isbn(), id)) {
            throw new ConflictoException("Ese ISBN ya pertenece a otro libro");
        }

        // Contar préstamos activos
        int prestamosActivos =
                peticionRepository.contarPrestamosActivosPorLibro(id);

        // No permitir reducir ejemplares por debajo de los préstamos activos
        if (libro.ejemplares() < prestamosActivos) {
            throw new ConflictoException(
                    "No se pueden reducir los ejemplares por debajo de los préstamos activos");
        }

        // Buscar categoría
        Categoria categoria = categoriaRepository.findById(libro.categoriaId())
                .orElseThrow(() ->
                        new RecursoNoEncontradoException("Categoría no encontrada"));

        // Modificar datos
        l.setIsbn(libro.isbn());
        l.setTitulo(libro.titulo());
        l.setAutor(libro.autor());
        l.setAnioPublicacion(libro.anioPublicacion());
        l.setCategoria(categoria);
        l.setEjemplares(libro.ejemplares());

        // Recalcular disponibles
        l.setDisponibles(libro.ejemplares() - prestamosActivos);

        return libroRepository.save(l);
    }

//    @Override
//    public void eliminar(Long id) {
//        if(!libroRepository.existsById(id)){
//            throw new RecursoNoEncontradoException("No existe el libro");
//        }
//
//        int l = (-1);
//        Libro l1 = null;
//
//        for(Libro lE : libroRepository.findAll()){
//            if(lE != null){
//                l = lE.getEjemplares();
//                l1 = lE;
//            }
//        }
//
//        if(l != (-1)){
//            Libro finalL = l1;
//            Optional<Libro> lEx = libroRepository.findAll().stream().filter((libro -> libro.getId() == finalL.getId())).findFirst();
//            
//            if(lEx.isPresent()){
//                l1.setEjemplares(lEx.get().getEjemplares() - 1);
//            }
//        }
//
//        libroRepository.deleteById(id);
//    }

    @Override
    public void eliminar(Long id) {

        // Buscar libro
        Libro libro = libroRepository.findById(id)
                .orElseThrow(() ->
                        new RecursoNoEncontradoException("No existe el libro"));

        // Comprobar préstamos activos
        int prestamosActivos =
                peticionRepository.contarPrestamosActivosPorLibro(id);

        if (prestamosActivos > 0) {
            throw new ConflictoException(
                    "No se puede eliminar un libro con préstamos activos");
        }

        // Eliminar libro
        libroRepository.delete(libro);
    }

}
