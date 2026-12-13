package es.decroly.biblioteca.services.categoria;

import es.decroly.biblioteca.domain.Categoria;
import es.decroly.biblioteca.domain.Libro;
import es.decroly.biblioteca.dto.Categoria.CategoriaCrearDto;
import es.decroly.biblioteca.exceptions.ConflictoException;
import es.decroly.biblioteca.exceptions.PeticionIncorrectaException;
import es.decroly.biblioteca.exceptions.RecursoNoEncontradoException;
import es.decroly.biblioteca.repositories.CategoriaRepository;
import es.decroly.biblioteca.repositories.LibroRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CategoriaServiceJpa implements CategoriaService{
    private final LibroRepository libroRepository;
    private final CategoriaRepository categoriaRepository;

    @Override
    public List<Categoria> listarCategorias() {
        return categoriaRepository.findAll();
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
    public Page<Libro> obtenerLibrosDeCategoria(Long id, Pageable pageable) {

        categoriaRepository.findById(id)
                .orElseThrow(() ->
                        new RecursoNoEncontradoException("No existe esa categoría"));

        return libroRepository.findAllByCategoriaId(id, pageable);
    }

    @Override
    public Categoria modificar(Long id, CategoriaCrearDto categoria) {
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
    public Page<Categoria> buscarNombreODescripcion(String texto, Pageable pageable) {
        return categoriaRepository
                .findDistinctByNombreContainingIgnoreCaseOrDescripcionContainingIgnoreCase(
                        texto, texto, pageable);
    }

    @Transactional
    @Override
    public int trasladar(Long origen, Long destino, boolean todos, Long idLibro) {

        Categoria catOrigen = categoriaRepository.findById(origen)
                .orElseThrow(() -> new RecursoNoEncontradoException(
                        "No existe la categoría de origen: " + origen));

        Categoria catDestino = categoriaRepository.findById(destino)
                .orElseThrow(() -> new RecursoNoEncontradoException(
                        "No existe la categoría de destino: " + destino));

        if (origen.equals(destino)) {
            throw new PeticionIncorrectaException(
                    "La categoría de origen y destino no pueden ser iguales");
        }

        List<Libro> librosOrigen = libroRepository.findByCategoria_Id(origen);

        if (librosOrigen.isEmpty()) {
            throw new PeticionIncorrectaException(
                    "La categoría de origen no contiene libros");
        }

        // Trasladar todos los libros
        if (todos) {

            for (Libro libro : librosOrigen) {
                libro.setCategoria(catDestino);
                libroRepository.save(libro);
            }

            return librosOrigen.size();
        }

        // Trasladar solamente un libro
        if (idLibro == null) {
            throw new PeticionIncorrectaException(
                    "Debes indicar el ID del libro que deseas trasladar");
        }

        Libro libroSeleccionado = libroRepository.findById(idLibro)
                .orElseThrow(() -> new RecursoNoEncontradoException(
                        "No existe el libro con ID: " + idLibro));

        if (!libroSeleccionado.getCategoria().getId().equals(origen)) {
            throw new PeticionIncorrectaException(
                    "El libro indicado no pertenece a la categoría de origen");
        }

        libroSeleccionado.setCategoria(catDestino);
        libroRepository.save(libroSeleccionado);

        return 1;
    }

//    @Transactional
//    @Override
//    public int trasladar(Long origen, Long destino){
//        System.out.println("¿Transacción activa? "
//                + TransactionSynchronizationManager.isActualTransactionActive());
//
//
//        List<Libro> librosOrigin = libroRepository.findByCategoriaId2(origen);
//
//        List<Libro> librosDestiny1 = libroRepository.findByCategoriaId2(destino);
//
//        if(librosOrigin != null && librosDestiny1 != null){
//            if(librosOrigin.size() > 1){
//                System.out.println("¿Desea migrar de categoria origen (" + origen + ") a destino (" + destino + "), todos los libros coincidentes? -> \n");
//
//                System.out.println(categoriaRepository.findAll().stream()
//                        .filter(categoria -> categoria.getId() == librosOrigin.indexOf(libroRepository.findByCategoriaId1(categoria.getId()))));
//
//                Scanner sc = new Scanner(System.in);
//
//                System.out.println("S/N? ");
//                String response = sc.nextLine();
//
//                if(response.equalsIgnoreCase("S")){
//                    List<Libro> librosDestiny2 = libroRepository.findByCategoriaId2(destino);
//
//                    Categoria catDestino = categoriaRepository.findById(destino)
//                            .orElseThrow(() -> new RecursoNoEncontradoException("Categoría no encontrada"));
//
//                    for(Libro l : librosDestiny2){
//                        l.setCategoria(catDestino);
//                        libroRepository.save(l);
//                    }
//
//                }else{
//                    Libro l1 = libroRepository.findByCategoriaId1(destino);
//
//                    if(l1 == null){
//                        throw new PeticionIncorrectaException("No existe el libro con la categoria de origen: " + categoriaRepository.findById(origen).get().getId() + ", " + categoriaRepository.findById(origen).get().getNombre());
//
//                    }else{
//
//                        Categoria catDestino = categoriaRepository.findById(destino)
//                                .orElseThrow(() -> new RecursoNoEncontradoException("Categoría no encontrada"));
//                        
//                        if(l1.getCategoria() != null){
//                            l1.setCategoria(catDestino);
//                        }
//
//                        libroRepository.save(l1);
//                    }
//                }
//            }
//
//
//        }else {
//            if (librosOrigin == null) {
//                for (int i = 0; i < librosOrigin.size(); i++) {
//                    throw new PeticionIncorrectaException("No existe la categoria de origen, de id : " + libroRepository.findByCategoriaId1(origen).getCategoria().getId() + ", " + categoriaRepository.findById(origen).get().getNombre());
//                }
//            }
//            if (librosDestiny1 == null) {
//                for (int i = 0; i < librosDestiny1.size(); i++) {
//                    throw new PeticionIncorrectaException("No existe la categoria de destino, de id : " + libroRepository.findByCategoriaId1(destino).getCategoria().getId() + ", " + categoriaRepository.findById(destino).get().getNombre());
//                }
//            }
//
//        }
//
//        return 0;
//    }
}
