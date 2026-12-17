package es.decroly.biblioteca.services.Peticiones;

import es.decroly.biblioteca.domain.Libro;
import es.decroly.biblioteca.domain.Peticion;
import es.decroly.biblioteca.dto.Paginado.PaginaDto;
import es.decroly.biblioteca.dto.Peticiones.PeticionCrearDto;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.time.LocalDate;
import java.util.Optional;

public interface PeticionService {
    PaginaDto<Peticion> listar(Pageable pageable);

    PaginaDto<Peticion> listarActivos(Pageable pageable);

    PaginaDto<Peticion> listarVencidos(LocalDate now, Pageable pageable);


    long nPrestamosActivos(Long id);

    Optional<Peticion> buscarPorId(Long id);
    Peticion crear(PeticionCrearDto datos);
    Peticion devolver(Long id);

    PaginaDto<Libro> listarActivosPorSocio(String socio, Pageable pageable);

    /**
     * Modifica un préstamo existente.
     *
     * @param id identificador del préstamo
     * @param datos nuevos datos del préstamo
     * @return préstamo modificado
     */
    Peticion modificar(Long id, PeticionCrearDto datos);
}
