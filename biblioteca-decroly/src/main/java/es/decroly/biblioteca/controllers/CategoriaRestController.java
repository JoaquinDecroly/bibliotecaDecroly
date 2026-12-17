package es.decroly.biblioteca.controllers;

import es.decroly.biblioteca.domain.Categoria;
import es.decroly.biblioteca.domain.Libro;
import es.decroly.biblioteca.dto.Categoria.CategoriaCrearDto;
import es.decroly.biblioteca.dto.Categoria.CategoriaDto;
import es.decroly.biblioteca.dto.Libro.LibroRespuestaDto;
import es.decroly.biblioteca.dto.Paginado.PaginaDto;
import es.decroly.biblioteca.services.categoria.CategoriaService;
import es.decroly.biblioteca.services.libro.LibroService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Controlador REST encargado de la API de categorías.
 *
 * <p>Expone operaciones para listar, buscar, crear, modificar y eliminar categorías,
 * así como para consultar sus libros y trasladarlos a otra categoría. Los datos
 * recibidos se validan con Jakarta Validation y las operaciones siguen las reglas
 * de dominio implementadas por {@code CategoriaService}.</p>
 *
 * @author Equipo de desarrollo de Biblioteca Decroly
 * @version 1.0
 */
@Tag(name = "Categorías", description = "Gestión de categorías")
@RequestMapping("api/categorias")
@RestController
@RequiredArgsConstructor
public class CategoriaRestController {
    /** Servicio de categorías para la lógica de negocio */
    private final CategoriaService categoriaService;
    /** Servicio de libros para obtener los libros de una categoría */
    private final LibroService libroService;

    /**
     * Endpoint para listar todas las categorías del sistema.
     * GET /api/categorias
     *
     * @return Lista completa de categorías
     */
    @Operation(summary = "Listar todas las categorías")
    @ApiResponse(responseCode = "200", description = "Esta es la colección de categorías")
    @GetMapping
    public PaginaDto<Categoria> listarCategorias(Pageable pageable) {
        return categoriaService.listarCategorias(pageable);
    }

    /**
     * Endpoint para obtener una categoría por su ID.
     * GET /api/categorias/{id}
     *
     * @param id Identificador de la categoría
     * @return Categoría encontrada
     */
    @Operation(summary = "Obtener una categoría por id")
    @ApiResponse(responseCode = "200", description = "Categoría encontrada")
    @ApiResponse(responseCode = "404", description = "Categoría no encontrada",
            content = @Content(mediaType = "application/problem+json", schema = @Schema(implementation = ProblemDetail.class)))
    @GetMapping("/{id}")
    public Categoria getCategoriaById( @Valid @PathVariable Long id) {
        return categoriaService.buscarPorId(id);
    }

    /**
     * Endpoint para listar libros de una categoría específica.
     * GET /api/categorias/{id}/libros
     *
     * @param id Identificador de la categoría
     * @return Lista de libros de la categoría
     */
    @Operation(summary = "Obtener libros por categoría")
    @ApiResponse(responseCode = "200", description = "Libros de la categoría (lista vacía si no tiene ninguno)")
    @ApiResponse(responseCode = "404", description = "Categoría no encontrada",
            content = @Content(mediaType = "application/problem+json", schema = @Schema(implementation = ProblemDetail.class)))
    @GetMapping("/{id}/libros")
    public PaginaDto<LibroRespuestaDto> listarLibrosCategoria(
            @PathVariable Long id, Pageable pageable) {

        PaginaDto<Libro> libros = categoriaService.obtenerLibrosDeCategoria(id, pageable);

        return new PaginaDto<>(
                libros.contenido().stream().map(this::convertirADto).toList(),
                libros.pagina(),
                libros.tamano(),
                libros.totalElementos(),
                libros.totalPaginas()
        );
    }

    /**
     * Endpoint para crear una nueva categoría.
     * POST /api/categorias
     *
     * @param dto DTO con los datos de la categoría a crear
     * @return Categoría creada
     */
    @Operation(summary = "Añadir una categoría")
    @ApiResponse(responseCode = "201", description = "Categoría añadida exitosamente")
    @ApiResponse(responseCode = "400", description = "Datos no válidos (nombre vacío o de más de 50 caracteres)",
            content = @Content(mediaType = "application/problem+json", schema = @Schema(implementation = ProblemDetail.class)))
    @ApiResponse(responseCode = "409", description = "Ya existe una categoría con ese nombre",
            content = @Content(mediaType = "application/problem+json", schema = @Schema(implementation = ProblemDetail.class)))
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Categoria add(@Valid @RequestBody CategoriaCrearDto dto) {
        return categoriaService.crear(dto);
    }

    /**
     * Endpoint para modificar una categoría existente.
     * PUT /api/categorias/{id}
     *
     * @param id Identificador de la categoría a modificar
     * @param dto DTO con los nuevos datos de la categoría
     * @return Categoría modificada
     */
    @Operation(summary = "Modificar una categoría por id")
    @ApiResponse(responseCode = "200", description = "Categoría encontrada y modificada exitosamente")
    @ApiResponse(responseCode = "400", description = "Datos no válidos (nombre vacío o de más de 50 caracteres)",
            content = @Content(mediaType = "application/problem+json", schema = @Schema(implementation = ProblemDetail.class)))
    @ApiResponse(responseCode = "404", description = "Categoría no encontrada, y por ende, no modificada",
            content = @Content(mediaType = "application/problem+json", schema = @Schema(implementation = ProblemDetail.class)))
    @ApiResponse(responseCode = "409", description = "Otra categoría ya tiene ese nombre",
            content = @Content(mediaType = "application/problem+json", schema = @Schema(implementation = ProblemDetail.class)))
    @PutMapping("/{id}")
    public Categoria modProd(@Valid @PathVariable Long id, @Valid @RequestBody CategoriaCrearDto dto) {
        return categoriaService.modificar(id, dto);
    }

    /**
     * Endpoint para eliminar una categoría.
     * DELETE /api/categorias/{id}
     *
     * @param id Identificador de la categoría a eliminar
     */
    @Operation(summary = "Borrar una categoría por id")
    @ApiResponse(responseCode = "204", description = "Categoría encontrada y suprimida")
    @ApiResponse(responseCode = "404", description = "Categoría no encontrada, y por ende, no suprimida",
            content = @Content(mediaType = "application/problem+json", schema = @Schema(implementation = ProblemDetail.class)))
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void remove(@Valid  @PathVariable Long id) {
        categoriaService.eliminar(id);
    }


    
    @Operation(summary = "Buscar categorías por nombre o descripción")
    @ApiResponse(responseCode = "200", description = "Categorías encontradas")
    @GetMapping("/buscar")
    public PaginaDto<Categoria> buscarNombreODescripcion(
            @RequestParam String texto, Pageable pageable) {
        return categoriaService.buscarNombreODescripcion(texto, pageable);
    }

    /**
     * Traslada uno o todos los libros entre categorías.
     *
     * @param origen identificador de la categoría de origen
     * @param destino identificador de la categoría de destino
     * @param todos indica si se trasladan todos los libros
     * @param idLibro identificador del libro individual
     * @return número de libros trasladados
     */
    @Operation(summary = "Trasladar libros entre categorías")
    @PutMapping("/trasladar")
    public int trasladar(
            @RequestParam Long origen,
            @RequestParam Long destino,
            @RequestParam(defaultValue = "false") boolean todos,
            @RequestParam(required = false) Long idLibro) {
        return categoriaService.trasladar(origen, destino, todos, idLibro);
    }

    private LibroRespuestaDto convertirADto(Libro l) {

        return new LibroRespuestaDto(
                l.getId(),
                l.getIsbn(),
                l.getTitulo(),
                l.getAutor(),
                l.getAnioPublicacion(),
                l.getEjemplares(),
                l.getDisponibles(),
                l.getCategoria().getId()
        );
    }
}
