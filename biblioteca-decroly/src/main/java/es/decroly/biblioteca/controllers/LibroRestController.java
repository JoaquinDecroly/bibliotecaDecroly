package es.decroly.biblioteca.controllers;

import es.decroly.biblioteca.domain.Libro;
import es.decroly.biblioteca.dto.Libro.LibroCrearDto;
import es.decroly.biblioteca.dto.Libro.LibroDto;
import es.decroly.biblioteca.dto.Libro.LibroRespuestaDto;
import es.decroly.biblioteca.dto.Paginado.PaginaDto;
import es.decroly.biblioteca.services.libro.LibroService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.*;

import java.util.List;

// ================== AUXILIARES ==================
// @RestController -> Clase que devuelve JSON
// @RequiredArgsConstructor -> Lombok crea el constructor con los atributos final (inyección por constructor)
// @PathVariable   -> Valor de la ruta      -> /libros/{id}
// @RequestParam   -> Valor tras el ?       -> /libros?autor=Ana
// @RequestBody    -> JSON del body a objeto Java (POST/PUT/PATCH)
// @ResponseStatus -> Fija el código HTTP de respuesta

@Tag(name = "Libros", description = "Gestión de libros")
@RequestMapping("api/libros")
@RestController
@RequiredArgsConstructor
public class LibroRestController {
    /** Servicio de libros para la lógica de negocio */
    private final LibroService libroService;

    // ================== ENDPOINTS LIBROS ==================
    // Ruta base: /api/libros

    // GET    /api/libros                -> Lista TODOS los libros; con ?autor= filtra por autor | @RequestParam autor
    // GET    /api/libros/disponibles    -> Lista libros DISPONIBLES
    // GET    /api/libros/{id}           -> Obtiene UN libro por id       | @PathVariable id
    // POST   /api/libros                -> CREA un libro                 | @RequestBody LibroPeticionDto
    // PUT    /api/libros/{id}           -> MODIFICA un libro por id      | @PathVariable + @RequestBody
    // DELETE /api/libros/{id}           -> BORRA un libro por id         | @PathVariable id

    // Respuestas: 200 -> OK | 201 -> Creado | 204 -> Borrado | 400 -> Datos no válidos | 404 -> No encontrado | 409 -> ISBN repetido

    /**
     * Endpoint para listar los libros con algún ejemplar disponible.
     * GET /api/libros/disponibles
     *
     * @return Lista de libros disponibles
     */
    //----GET PARA OBTENER TODOS LOS LIBROS DISPONIBLES-----
    @Operation(summary = "Listar libros disponibles")
    @ApiResponse(responseCode = "200", description = "Libros con algún ejemplar disponible")
    @GetMapping("/disponibles")
    public PaginaDto<LibroRespuestaDto> listarLibrosDisponibles(Pageable pageable) {

        PaginaDto<Libro> libros = libroService.listarLibrosDisponibles(0, pageable);

        return new PaginaDto<>(
                libros.contenido().stream().map(this::convertirADto).toList(),
                libros.pagina(),
                libros.tamano(),
                libros.totalElementos(),
                libros.totalPaginas()
        );
    }

    /**
     * Endpoint para listar todos los libros del sistema.
     * Con el parámetro autor filtra por autor (contiene, sin distinguir mayúsculas).
     * Con el parámetro texto filtra por título o autor (contiene, sin distinguir mayúsculas).
     * Con el parámetro categoriaId filtra por categoría.
     * GET /api/libros
     * GET /api/libros?autor=texto
     * GET /api/libros?texto=texto
     * GET /api/libros?categoriaId=id
     *
     * @param autor Texto a buscar en el autor (opcional)
     * @param texto Texto a buscar en título o autor (opcional)
     * @param categoriaId ID de la categoría (opcional)
     * @return Lista de libros
     */
    //----GET PARA OBTENER TODOS LOS LIBROS (O LOS DE UN AUTOR)-------
//    @Operation(summary = "Listar todos los libros",
//            description = "Con ?autor= filtra por autor (contiene, sin distinguir mayúsculas)")
//    @ApiResponse(responseCode = "200", description = "Mostrando los libros de la colección")
//    @GetMapping
//    public Page<Libro> listarLibros(
//            @Parameter(description = "Texto que debe contener el autor", example = "king")
//            @RequestParam(required = false) String autor,
//            @RequestParam(required = false) String texto,
//            @RequestParam(required = false) Long categoriaId,
//            @PageableDefault(size = 10, sort = "titulo" ) Pageable pageable) {
//
//        // Filtro por autor
//        if (autor != null && !autor.isBlank()) {
//            return libroService.listarLibrosDeAutor(autor, pageable);
//        }
//
//        // Filtro por texto
//        if (texto != null && !texto.isBlank()) {
//            return libroService.listarLibrosPorTexto(texto, pageable);
//        }
//
//        // Filtro por categoría
//        if (categoriaId != null && categoriaId > 0) {
//            return libroService.listarLibrosPorCategoriaId(categoriaId, pageable);
//        }
//
//        // Sin filtros: listar todos
//        return libroService.listarTodos(pageable);
//    }

    @GetMapping
    public PaginaDto<LibroRespuestaDto> listarLibros(
            @RequestParam(required = false) String autor,
            @RequestParam(required = false) String texto,
            @RequestParam(required = false) Long categoriaId,
            Pageable pageable) {

        PaginaDto<Libro> libros;

        if (autor != null && !autor.isBlank()) {
            libros = libroService.listarLibrosDeAutor(autor, pageable);

        } else if (texto != null && !texto.isBlank()) {
            libros = libroService.listarLibrosPorTexto(texto, pageable);

        } else if (categoriaId != null) {
            libros = libroService.listarLibrosPorCategoriaId(categoriaId, pageable);

        } else {
            libros = libroService.listarLibros(pageable);
        }

        return new PaginaDto<>(
                libros.contenido().stream().map(this::convertirADto).toList(),
                libros.pagina(),
                libros.tamano(),
                libros.totalElementos(),
                libros.totalPaginas()
        );
    }

    /**
     * Endpoint para obtener un libro por su ID.
     * GET /api/libros/{id}
     *
     * @param id Identificador del libro
     * @return Libro encontrado
     */
    //----GET PARA OBTENER UN LIBRO POR ID-----
    @Operation(summary = "Obtener un Libro por id")
    @ApiResponse(responseCode = "200", description = "Libro encontrado")
    @ApiResponse(responseCode = "404", description = "Libro no encontrado",
            content = @Content(mediaType = "application/problem+json", schema = @Schema(implementation = ProblemDetail.class)))
    @GetMapping("/{id}")
    public LibroRespuestaDto getLibroById(@Valid @PathVariable Long id) {
        return convertirADto(libroService.buscarPorId(id));
    }

    /**
     * Endpoint para crear un nuevo libro.
     * POST /api/libros
     *
     * @param dto DTO con los datos del libro a crear
     * @return Libro creado
     */
    //---POST PARA CREAR UN LIBRO----
    @Operation(summary = "Añadir un libro")
    @ApiResponse(responseCode = "201", description = "Libro añadido exitosamente")
    @ApiResponse(responseCode = "400", description = "Datos no válidos (ISBN sin 13 cifras, falta título o autor, ejemplares menor que 1 o categoría que no existe)",
            content = @Content(mediaType = "application/problem+json", schema = @Schema(implementation = ProblemDetail.class)))
    @ApiResponse(responseCode = "409", description = "Ya existe un libro con ese ISBN",
            content = @Content(mediaType = "application/problem+json", schema = @Schema(implementation = ProblemDetail.class)))
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public LibroRespuestaDto add(@Valid @RequestBody LibroCrearDto dto) {
        Libro l = libroService.crear(dto);
        return convertirADto(l);
    }

    /**
     * Endpoint para modificar un libro existente.
     * PUT /api/libros/{id}
     *
     * @param id Identificador del libro a modificar
     * @param dto DTO con los nuevos datos del libro
     * @return Libro modificado
     */
    //-----PUT PARA MODIFICAR UN LIBRO POR ID-----
    @Operation(summary = "Modificar un Libro por id")
    @ApiResponse(responseCode = "200", description = "Libro encontrado y modificado exitosamente")
    @ApiResponse(responseCode = "400", description = "Datos no válidos (ISBN sin 13 cifras, falta título o autor, ejemplares menor que 1 o categoría que no existe)",
            content = @Content(mediaType = "application/problem+json", schema = @Schema(implementation = ProblemDetail.class)))
    @ApiResponse(responseCode = "404", description = "Libro no encontrado, y por ende, no modificado",
            content = @Content(mediaType = "application/problem+json", schema = @Schema(implementation = ProblemDetail.class)))
    @ApiResponse(responseCode = "409", description = "Otro libro ya tiene ese ISBN",
            content = @Content(mediaType = "application/problem+json", schema = @Schema(implementation = ProblemDetail.class)))
    @PutMapping("/{id}")
    public LibroRespuestaDto modProd(@PathVariable Long id, @Valid @RequestBody LibroDto dto) {
        Libro l = libroService.modificar(id, dto);
        return convertirADto(l);
    }

    /**
     * Endpoint para eliminar un libro.
     * DELETE /api/libros/{id}
     *
     * @param id Identificador del libro a eliminar
     */
    //------DELETE PARA BORRAR LIBRO POR ID-----
    @Operation(summary = "Borrar un Libro por id")
    @ApiResponse(responseCode = "204", description = "Libro encontrado y eliminado exitosamente")
    @ApiResponse(responseCode = "404", description = "Libro no encontrado, y por ende, no eliminado",
            content = @Content(mediaType = "application/problem+json", schema = @Schema(implementation = ProblemDetail.class)))
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void remove(@Valid @PathVariable Long id) {
        libroService.eliminar(id);
    }

    //-------AUXILIAR---------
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
