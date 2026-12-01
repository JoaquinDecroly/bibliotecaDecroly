package es.decroly.biblioteca.services.categoria;

import es.decroly.biblioteca.domain.Categoria;
import es.decroly.biblioteca.domain.Libro;
import es.decroly.biblioteca.dto.Categoria.CategoriaCrearDto;
import es.decroly.biblioteca.dto.Categoria.CategoriaDto;
import es.decroly.biblioteca.exceptions.PeticionIncorrectaException;
import es.decroly.biblioteca.exceptions.RecursoNoEncontradoException;
import es.decroly.biblioteca.repositories.CategoriaRepository;
import es.decroly.biblioteca.repositories.LibroRepository;
import jakarta.transaction.Transactional;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.support.TransactionSynchronizationManager;

import java.util.List;
import java.util.Scanner;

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

    @Override
    public Categoria crear(CategoriaCrearDto categoria) {
        Categoria cat = new Categoria();
        cat.setNombre(categoria.nombre());
        cat.setDescripcion(categoria.descripcion());

        return categoriaRepository.save(cat);
    }

    @Override
    public Categoria modificar(Long id, CategoriaCrearDto categoria) {
        Categoria cat = buscarPorId(id);
        cat.setNombre(categoria.nombre());
        cat.setDescripcion(categoria.descripcion());
        return categoriaRepository.save(cat);
    }

    @Override
    public void eliminar(Long id) {
        if(!categoriaRepository.existsById(id)){

        }
        categoriaRepository.deleteById(id);
    }

    @Override
    @Transactional
    public int trasladar(Long origen, Long destino){
        System.out.println("¿Transacción activa? "
                + TransactionSynchronizationManager.isActualTransactionActive());


        List<Categoria> dest = (List) categoriaRepository.findById(destino).orElse(null);

        if(dest.size() > 1){
            System.out.println("¿Desea migrar de categoria todos los libros coincidentes? -> \n");

            System.out.println(categoriaRepository.findAll().stream()
                    .filter(categoria -> categoria.getId() == dest.indexOf(dest.getFirst().getId())));

            Scanner sc = new Scanner(System.in);

            System.out.println("S/N? ");
            String response = sc.nextLine();

            if(response.equalsIgnoreCase("S")){
                List<Libro> libros = libroRepository.findByCategoriaId(origen);

                for(Libro l : libros){
                    l.setCategoriaId(dest.stream());
                }

            }else{


            }

        }

        if(dest == null){
            throw new PeticionIncorrectaException("No existe la categoria de destino: " + dest.getNombre());
        }

        return 0;
    }
}
