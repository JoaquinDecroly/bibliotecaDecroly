
package es.decroly.biblioteca.controllers;

import es.decroly.biblioteca.domain.Libro;
import es.decroly.biblioteca.domain.Peticion;
import es.decroly.biblioteca.dto.Libro.LibroRespuestaDto;
import es.decroly.biblioteca.dto.Paginado.PaginaDto;
import es.decroly.biblioteca.dto.Peticiones.PeticionCrearDto;
import es.decroly.biblioteca.dto.Peticiones.PeticionDto;
import es.decroly.biblioteca.exceptions.ConflictoException;
import es.decroly.biblioteca.services.Peticiones.PeticionService;
import es.decroly.biblioteca.services.libro.LibroService;
import es.decroly.biblioteca.services.libro.LibroServiceJpa;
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
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
/**
 * Controlador REST encargado de la API de préstamos.
 *
 * <p>Expone operaciones para consultar préstamos activos o vencidos, consultar los
 * libros activos de un socio, crear préstamos, registrar devoluciones y modificar
 * préstamos existentes. Las respuestas utilizan DTOs para evitar exponer entidades
 * JPA directamente.</p>
 *
 * @author Equipo de desarrollo de Biblioteca Decroly
 * @version 1.0
 */
@Tag(name = "Peticiones", description = "Gestión de peticiones de préstamo")
@RequestMapping("/api/prestamos")
@RestController
@RequiredArgsConstructor
public class PeticionRestContoller {

    /** Servicio de peticiones para la lógica de negocio */
    private final PeticionService peticionService;
    private final LibroServiceJpa libroServiceJpa;



    /**
     * Endpoint para listar los préstamos.
     * GET /api/prestamos
     * GET /api/prestamos?activos=true
     *
     * @param activos Indica si se quieren consultar únicamente los préstamos activos
     * @return Lista de préstamos
     */

    @Operation(summary = "Listar todos los préstamos")
    @ApiResponse(responseCode = "200", description = "Colección de préstamos")
    @GetMapping
    public PaginaDto<PeticionDto> listarPeticiones(
            @RequestParam(required = false) Boolean activos,
            Pageable pageable) {

        PaginaDto<Peticion> peticiones;

        if (Boolean.TRUE.equals(activos)) {
            peticiones = peticionService.listarActivos(pageable);
        } else {
            peticiones = peticionService.listar(pageable);
        }

        return new PaginaDto<>(
                peticiones.contenido().stream().map(this::convertirADto).toList(),
                peticiones.pagina(),
                peticiones.tamano(),
                peticiones.totalElementos(),
                peticiones.totalPaginas()
        );
    }


    /**
     * Endpoint para obtener los préstamos vencidos.
     * GET /api/prestamos/vencidos
     *
     * @return Lista de préstamos vencidos
     */

    @Operation(summary = "Listar préstamos vencidos")
    @ApiResponse(responseCode = "200", description = "Colección de préstamos vencidos")
    @GetMapping("/vencidos")
    public PaginaDto<PeticionDto> listarVencidos(Pageable pageable) {

        PaginaDto<Peticion> peticiones =
                peticionService.listarVencidos(LocalDate.now(), pageable);

        return new PaginaDto<>(
                peticiones.contenido().stream().map(this::convertirADto).toList(),
                peticiones.pagina(),
                peticiones.tamano(),
                peticiones.totalElementos(),
                peticiones.totalPaginas()
        );
    }


    /**
     * Endpoint para listar los libros activos de un socio.
     * GET /api/prestamos/socio?socio=Juan
     *
     * @param socio Nombre del socio para filtrar sus préstamos activos
     * @return Lista de libros activos del socio
     */
    @Operation(summary = "Listar libros activos de un socio")
    @ApiResponse(responseCode = "200", description = "Colección de libros activos del socio")
    @GetMapping("/socio")
    public PaginaDto<LibroRespuestaDto> listarLibrosActivosPorSocio(
            @RequestParam String socio,
            Pageable pageable) {

        PaginaDto<Libro> libros = peticionService.listarActivosPorSocio(socio, pageable);

        return new PaginaDto<>(
                libros.contenido().stream().map(this::convertirADtoLibro).toList(),
                libros.pagina(),
                libros.tamano(),
                libros.totalElementos(),
                libros.totalPaginas()
        );
    }


    /**
     * Endpoint para crear un nuevo préstamo.
     * POST /api/prestamos
     *
     * @param dto DTO con los datos del préstamo a crear
     * @return Préstamo creado
     */

    @Operation(summary = "Añadir un préstamo")
    @ApiResponse(responseCode = "201", description = "Préstamo añadido exitosamente")
    @ApiResponse(responseCode = "400", description = "Datos no válidos",
            content = @Content(mediaType = "application/problem+json",
                    schema = @Schema(implementation = ProblemDetail.class)))
    @ApiResponse(responseCode = "404", description = "Libro no encontrado",
            content = @Content(mediaType = "application/problem+json",
                    schema = @Schema(implementation = ProblemDetail.class)))
    @ApiResponse(responseCode = "409", description = "No hay ejemplares disponibles o se ha alcanzado el límite de préstamos",
            content = @Content(mediaType = "application/problem+json",
                    schema = @Schema(implementation = ProblemDetail.class)))
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public PeticionDto add(@Valid @RequestBody PeticionCrearDto dto) {
        Peticion p = peticionService.crear(dto);

        return convertirADto(p);
    }


    /**
     * Endpoint para registrar la devolución de un préstamo.
     * PUT /api/prestamos/{id}/devolucion
     *
     * @param id Identificador del préstamo a devolver
     * @return Préstamo actualizado
     */

    @Operation(summary = "Registrar la devolución de un préstamo")
    @ApiResponse(responseCode = "200", description = "Devolución registrada correctamente")
    @ApiResponse(responseCode = "404", description = "Préstamo no encontrado",
            content = @Content(mediaType = "application/problem+json",
                    schema = @Schema(implementation = ProblemDetail.class)))
    @ApiResponse(responseCode = "409", description = "El préstamo ya estaba devuelto",
            content = @Content(mediaType = "application/problem+json",
                    schema = @Schema(implementation = ProblemDetail.class)))
    @PutMapping("/{id}/devolucion")
    public PeticionDto devolver(@PathVariable Long id) {
        Peticion p = peticionService.devolver(id);

        return convertirADto(p);
    }

    /**
     * Modifica un préstamo existente.
     *
     * @param id identificador del préstamo
     * @param dto nuevos datos del préstamo
     * @return préstamo actualizado
     */
    @Operation(summary = "Modificar un préstamo")
    @PutMapping("/{id}")
    public PeticionDto modificar(
            @PathVariable Long id,
            @Valid @RequestBody PeticionCrearDto dto) {
        return convertirADto(peticionService.modificar(id, dto));
    }

    private PeticionDto convertirADto(Peticion p) {
        return new PeticionDto(
                p.getId(),
                p.getLibro().getId(),
                p.getLibro().getTitulo(),
                p.getNombreSocio(),
                p.getFechaPrestamo(),
                p.getFechaDevolucionPrevista(),
                p.getFechaDevolucion()
        );
    }

    private LibroRespuestaDto convertirADtoLibro(Libro l) {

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
