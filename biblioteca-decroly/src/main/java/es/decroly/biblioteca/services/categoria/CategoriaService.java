package es.decroly.biblioteca.services.categoria;

import es.decroly.biblioteca.domain.Categoria;
import es.decroly.biblioteca.domain.Libro;
import es.decroly.biblioteca.dto.Categoria.CategoriaCrearDto;
import es.decroly.biblioteca.dto.Paginado.PaginaDto;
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
    PaginaDto<Categoria> listarCategorias(Pageable pageable);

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


    PaginaDto<Libro> obtenerLibrosDeCategoria(Long id, Pageable pageable);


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

    PaginaDto<Categoria> buscarNombreODescripcion(String texto, Pageable pageable);

    /**
     * Traslada uno o todos los libros entre dos categorías.
     *
     * @param origen categoría de origen
     * @param destino categoría de destino
     * @param todos indica si se trasladan todos los libros
     * @param idLibro identificador del libro individual
     * @return número de libros trasladados
     */
    int trasladar(Long origen, Long destino, boolean todos, Long idLibro);
}
