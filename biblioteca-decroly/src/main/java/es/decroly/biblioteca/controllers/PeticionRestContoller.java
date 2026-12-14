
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
import java.util.List;
import java.util.Optional;

// ================== AUXILIARES ==================
// @RestController -> Clase que devuelve JSON
// @RequiredArgsConstructor -> Lombok crea el constructor con los atributos final
// @PathVariable -> Valor de la ruta
// @RequestParam -> Valor tras el ?
// @RequestBody -> JSON del body a objeto Java
// @ResponseStatus -> Fija el código HTTP de respuesta

@Tag(name = "Peticiones", description = "Gestión de peticiones de préstamo")
@RequestMapping("/api/prestamos")
@RestController
@RequiredArgsConstructor
public class PeticionRestContoller {

    /** Servicio de peticiones para la lógica de negocio */
    private final PeticionService peticionService;
    private final LibroServiceJpa libroServiceJpa;


    // ================== ENDPOINTS PETICIONES ==================
    // Ruta base: /api/prestamos


    /**
     * Endpoint para listar los préstamos.
     * GET /api/prestamos
     * GET /api/prestamos?activos=true
     *
     * @param activos Indica si se quieren consultar únicamente los préstamos activos
     * @return Lista de préstamos
     */
    //----GET PARA OBTENER TODAS LAS PETICIONES-----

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
    //----GET PARA OBTENER LOS PRÉSTAMOS VENCIDOS----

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
     * Endpoint para crear un nuevo préstamo.
     * POST /api/prestamos
     *
     * @param dto DTO con los datos del préstamo a crear
     * @return Préstamo creado
     */
    //-----POST PARA AÑADIR PETICIÓN-----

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
//        Libro l = libroService.buscarPorId(dto.libroId());
//        Optional<Peticion> p = peticionService.buscarPorId(dto.libroId());
//
//        if(l != null) {
//            if(p.isEmpty()){
//                return peticionService.crear(dto);
//            }else{
//                throw new ConflictoException("Dicha petición ya existe");
//            }
//        }else{
//            throw new ConflictoException("El libro que quiere o no existe, o no se encontró");
//        }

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
    //----PUT PARA REGISTRAR LA DEVOLUCIÓN----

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
//        Libro l = libroService.buscarPorId(id);
//        Optional<Peticion> p = peticionService.buscarPorId(id);
//
//        if(l != null) {
//            if(p.isPresent()){
//                peticionService.devolver(id);
//            }else{
//                throw new ConflictoException("Dicha petición no existe");
//            }
//        }else{
//            throw new ConflictoException("El libro que quiere o no existe, o no se encontró");
//        }

        Peticion p = peticionService.devolver(id);

        return convertirADto(p);
    }

    /**
     * Endpoint para consultar los libros de los préstamos activos de un socio.
     * GET /api/prestamos?socio=Juan
     *
     * @param socio Nombre o parte del nombre del socio
     * @param pageable Datos de paginación
     * @return Página de libros asociados a préstamos activos del socio
     */
    @Operation(summary = "Consultar préstamos activos por socio")
    @ApiResponse(responseCode = "200", description = "Libros de los préstamos activos del socio")
    @GetMapping
    public ResponseEntity<PaginaDto<LibroRespuestaDto>> listarActivosPorSocio(
            @RequestParam String socio,
            Pageable pageable) {

        PaginaDto<Libro> libros = peticionService.listarActivosPorSocio(socio, pageable);

        PaginaDto<LibroRespuestaDto> respuesta =
            new PaginaDto<>(
                    libros.contenido().stream().map(this::convertirADtoLibro).toList(),
                    libros.pagina(),
                    libros.tamano(),
                    libros.totalElementos(),
                    libros.totalPaginas()
        );

        return ResponseEntity.ok(respuesta);
    }

    //-------AUXILIAR-----------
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
