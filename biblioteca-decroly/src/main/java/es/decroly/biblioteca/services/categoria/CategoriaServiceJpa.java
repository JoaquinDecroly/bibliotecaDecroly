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
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.List;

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
    
    

//    @Override
//    public Categoria crear(CategoriaCrearDto categoria) {
//        boolean exist = categoriaRepository.findAll().contains(categoria);
//        
//        if(!exist){
//            Categoria cat = new Categoria();
//            cat.setNombre(categoria.nombre());
//            cat.setDescripcion(categoria.descripcion());
//
//            return categoriaRepository.save(cat);
//        }else{
//            throw new ConflictoException("Esta categoría ya existe");
//        }
//    }
    @Override
    public Categoria crear(CategoriaCrearDto categoria) {
        validarCategoria(categoria);

        // Comprobar nombre repetido ignorando mayúsculas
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


    //-----------------------EXTRA------------------------
//    @Transactional
//    @Override
//    public int trasladar(Long origen, Long destino, boolean todos, Long idLibro) {
//
//        Categoria catOrigen = categoriaRepository.findById(origen)
//                .orElseThrow(() -> new RecursoNoEncontradoException(
//                        "No existe la categoría de origen: " + origen));
//
//        Categoria catDestino = categoriaRepository.findById(destino)
//                .orElseThrow(() -> new RecursoNoEncontradoException(
//                        "No existe la categoría de destino: " + destino));
//
//        if (origen.equals(destino)) {
//            throw new PeticionIncorrectaException(
//                    "La categoría de origen y destino no pueden ser iguales");
//        }
//
//        List<Libro> librosOrigen = libroRepository.findByCategoria_Id(origen);
//
//        if (librosOrigen.isEmpty()) {
//            throw new PeticionIncorrectaException(
//                    "La categoría de origen no contiene libros");
//        }
//
//        // Trasladar todos los libros
//        if (todos) {
//
//            for (Libro libro : librosOrigen) {
//                libro.setCategoria(catDestino);
//                libroRepository.save(libro);
//            }
//
//            return librosOrigen.size();
//        }
//
//        // Trasladar solamente un libro
//        if (idLibro == null) {
//            throw new PeticionIncorrectaException(
//                    "Debes indicar el ID del libro que deseas trasladar");
//        }
//
//        Libro libroSeleccionado = libroRepository.findById(idLibro)
//                .orElseThrow(() -> new RecursoNoEncontradoException(
//                        "No existe el libro con ID: " + idLibro));
//
//        if (!libroSeleccionado.getCategoria().getId().equals(origen)) {
//            throw new PeticionIncorrectaException(
//                    "El libro indicado no pertenece a la categoría de origen");
//        }
//
//        libroSeleccionado.setCategoria(catDestino);
//        libroRepository.save(libroSeleccionado);
//
//        return 1;
//    }
//
}
