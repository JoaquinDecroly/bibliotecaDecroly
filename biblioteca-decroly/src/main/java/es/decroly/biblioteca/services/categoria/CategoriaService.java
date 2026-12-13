package es.decroly.biblioteca.services.categoria;

import es.decroly.biblioteca.domain.Categoria;
import es.decroly.biblioteca.domain.Libro;
import es.decroly.biblioteca.dto.Categoria.CategoriaCrearDto;
import es.decroly.biblioteca.exceptions.RecursoNoEncontradoException;
import jakarta.transaction.Transactional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

/**
 * Interfaz que define las operaciones de servicio para la gestión de categorías.
 * Proporciona métodos para listar, buscar, crear, modificar y eliminar categorías de libros.
 */
public interface CategoriaService {
    /**
     * Lista todas las categorías del sistema.
     *
     * @return Lista completa de categorías
     */
    List<Categoria> listarCategorias();

    /**
     * Busca una categoría por su identificador.
     *
     * @param id Identificador de la categoría
     * @return Categoría encontrada
     * @throws NotFoundException si no existe una categoría con ese ID
     */
    Categoria buscarPorId(Long id);

    /**
     * Comprueba si existe una categoría con ese identificador.
     *
     * @param id Identificador de la categoría
     * @return true si existe la categoría, false si no existe
     */
    boolean existePorId(Long id);


    Page<Libro> obtenerLibrosDeCategoria(Long id, Pageable pageable);


    /**
     * Crea una nueva categoría en el sistema.
     *
     * @param categoria DTO con los datos de la categoría a crear
     * @return Categoría creada con su ID asignado
     * @throws BadRequestException si los datos son inválidos
     */
    Categoria crear(CategoriaCrearDto categoria);

    /**
     * Modifica una categoría existente.
     *
     * @param id Identificador de la categoría a modificar
     * @param categoria DTO con los nuevos datos de la categoría
     * @return Categoría modificada
     * @throws NotFoundException si no existe la categoría
     * @throws BadRequestException si los datos son inválidos
     */
    Categoria modificar(Long id, CategoriaCrearDto categoria);

    /**
     * Elimina una categoría del sistema.
     *
     * @param id Identificador de la categoría a eliminar
     * @throws NotFoundException si no existe la categoría
     */
    void eliminar(Long id);

    Page<Categoria> buscarNombreODescripcion(String texto, Pageable pageable);

    @Transactional
    int trasladar(Long origen, Long destino, boolean todos, Long idLibro);
}
