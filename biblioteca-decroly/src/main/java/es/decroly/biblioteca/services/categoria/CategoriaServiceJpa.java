package es.decroly.biblioteca.services.categoria;

import es.decroly.biblioteca.domain.Categoria;
import es.decroly.biblioteca.domain.Libro;
import es.decroly.biblioteca.dto.Categoria.CategoriaCrearDto;
import es.decroly.biblioteca.dto.Paginado.PaginaDto;
import es.decroly.biblioteca.exceptions.ConflictoException;
import es.decroly.biblioteca.exceptions.PeticionIncorrectaException;
import es.decroly.biblioteca.exceptions.RecursoNoEncontradoException;
import es.decroly.biblioteca.repositories.CategoriaRepository;
import es.decroly.biblioteca.repositories.LibroRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * Implementación JPA de las operaciones de gestión de categorías.
 *
 * <p>Valida los datos recibidos, delega las consultas y modificaciones en los
 * repositorios JPA y aplica las reglas de integridad propias del dominio. Impide
 * crear nombres duplicados, eliminar categorías con libros asociados y trasladar
 * libros a una categoría inválida.</p>
 *
 * @author Equipo de desarrollo de Biblioteca Decroly
 * @version 1.0
 * @see es.decroly.biblioteca.services.categoria.CategoriaService
 */
@Service
@RequiredArgsConstructor
public class CategoriaServiceJpa implements CategoriaService{
    private final LibroRepository libroRepository;
    private final CategoriaRepository categoriaRepository;

    @Override
    public PaginaDto<Categoria> listarCategorias(Pageable pageable) {
        return PaginaDto.desde(categoriaRepository.findAll(pageable));
    }

    @Override
    public Categoria buscarPorId(Long id) {
        Categoria c = categoriaRepository.findById(id)
                .orElse(null);

        if(c == null){
            throw new RecursoNoEncontradoException("No existe esa categoria");
        }

        return c;
    }

    @Override
    public boolean existePorId(Long id) {
        return categoriaRepository.existsById(id);
    }
    
    

    @Override
    public Categoria crear(CategoriaCrearDto categoria) {
        validarCategoria(categoria);

        if (categoriaRepository.existsByNombreIgnoreCase(categoria.nombre())) {
            throw new ConflictoException("Esta categoría ya existe");
        }
    
        Categoria cat = new Categoria();
    
        cat.setNombre(categoria.nombre());
        cat.setDescripcion(categoria.descripcion());
    
        return categoriaRepository.save(cat);
    }

    @Override
    public PaginaDto<Libro> obtenerLibrosDeCategoria(Long id, Pageable pageable) {

        categoriaRepository.findById(id)
                .orElseThrow(() ->
                        new RecursoNoEncontradoException("No existe esa categoría"));

        return PaginaDto.desde(libroRepository.findAllByCategoriaId(id, pageable));
    }

    @Override
    public Categoria modificar(Long id, CategoriaCrearDto categoria) {
        validarCategoria(categoria);
        Categoria cat = buscarPorId(id);

        if (categoriaRepository.existsByNombreIgnoreCaseAndIdNot(categoria.nombre(), id)) {
            throw new ConflictoException("El nombre de la categoría ya pertenece a otra categoría");
        }

        cat.setNombre(categoria.nombre());
        cat.setDescripcion(categoria.descripcion());

        return categoriaRepository.save(cat);
    }


    @Override
    public void eliminar(Long id) {

        if (!categoriaRepository.existsById(id)) {
            throw new RecursoNoEncontradoException("Dicha categoría no existe");
        }

        if (libroRepository.existsByCategoriaId(id)) {
            throw new ConflictoException("No se puede eliminar la categoría porque tiene libros asociados");
        }

        categoriaRepository.deleteById(id);
    }

    @Override
    public PaginaDto<Categoria> buscarNombreODescripcion(String texto, Pageable pageable) {
        return PaginaDto.desde(categoriaRepository
                .findDistinctByNombreContainingIgnoreCaseOrDescripcionContainingIgnoreCase(
                        texto, texto, pageable));
    }

    private void validarCategoria(CategoriaCrearDto categoria) {
        if (categoria == null) {
            throw new PeticionIncorrectaException("La categoría es obligatoria");
        }
        if (categoria.nombre() == null || categoria.nombre().trim().isEmpty()) {
            throw new PeticionIncorrectaException("El nombre es obligatorio");
        }
        if (categoria.nombre().length() > 50) {
            throw new PeticionIncorrectaException("El nombre debe tener 50 caracteres como máximo");
        }
        if (categoria.descripcion() != null && categoria.descripcion().length() > 255) {
            throw new PeticionIncorrectaException("La descripción debe tener 255 caracteres como máximo");
        }
    }


    /**
     * Traslada libros desde una categoría a otra.
     *
     * @param origen identificador de la categoría de origen
     * @param destino identificador de la categoría de destino
     * @param todos true para trasladar todos los libros
     * @param idLibro identificador del libro individual, si todos es false
     * @return número de libros trasladados
     */
    @Override
    @Transactional
    public int trasladar(Long origen, Long destino, boolean todos, Long idLibro) {
        categoriaRepository.findById(origen)
                .orElseThrow(() -> new RecursoNoEncontradoException(
                        "No existe la categoría de origen: " + origen));
        Categoria catDestino = categoriaRepository.findById(destino)
                .orElseThrow(() -> new RecursoNoEncontradoException(
                        "No existe la categoría de destino: " + destino));

        if (origen.equals(destino)) {
            throw new PeticionIncorrectaException(
                    "La categoría de origen y destino no pueden ser iguales");
        }

        if (todos) {
            List<Libro> librosOrigen = libroRepository.findAllByCategoriaId(origen);
            if (librosOrigen.isEmpty()) {
                throw new PeticionIncorrectaException(
                        "La categoría de origen no contiene libros");
            }
            for (Libro libro : librosOrigen) {
                libro.setCategoria(catDestino);
            }
            libroRepository.saveAll(librosOrigen);
            return librosOrigen.size();
        }

        if (idLibro == null) {
            throw new PeticionIncorrectaException(
                    "Debes indicar el ID del libro que deseas trasladar");
        }
        Libro libro = libroRepository.findById(idLibro)
                .orElseThrow(() -> new RecursoNoEncontradoException(
                        "No existe el libro con ID: " + idLibro));
        if (libro.getCategoria() == null
                || !libro.getCategoria().getId().equals(origen)) {
            throw new PeticionIncorrectaException(
                    "El libro indicado no pertenece a la categoría de origen");
        }
        libro.setCategoria(catDestino);
        libroRepository.save(libro);
        return 1;
    }
}
