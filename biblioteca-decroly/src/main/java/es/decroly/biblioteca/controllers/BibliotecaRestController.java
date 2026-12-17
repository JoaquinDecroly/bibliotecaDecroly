package es.decroly.biblioteca.controllers;

import es.decroly.biblioteca.dto.BibliotecaInfoDto;
import es.decroly.biblioteca.services.Biblioteca.BibliotecaService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Controlador REST con la información general de la biblioteca.
 */
@Tag(name = "Biblioteca", description = "Información general de la biblioteca")
@RequestMapping("api/biblioteca")
@RestController
@RequiredArgsConstructor
public class BibliotecaRestController {
    /** Servicio con la información de la biblioteca */
    private final BibliotecaService bibliotecaService;

    /**
     * Endpoint para obtener la información general de la biblioteca.
     * GET /api/biblioteca/info
     *
     * @return Nombre de la biblioteca, máximo de préstamos y días de préstamo
     */
    @Operation(summary = "Información de la biblioteca",
            description = "Devuelve el nombre de la biblioteca, el máximo de préstamos y los días de préstamo configurados")
    @ApiResponse(responseCode = "200", description = "Información de la biblioteca")
    @GetMapping("/info")
    public BibliotecaInfoDto obtenerInfoBiblioteca() {
        return bibliotecaService.obtenerInfoBiblio();
    }
}
