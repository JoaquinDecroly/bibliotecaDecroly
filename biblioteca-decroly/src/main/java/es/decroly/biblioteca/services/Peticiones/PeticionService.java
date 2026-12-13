package es.decroly.biblioteca.services.Peticiones;

import es.decroly.biblioteca.domain.Libro;
import es.decroly.biblioteca.domain.Peticion;
import es.decroly.biblioteca.dto.Peticiones.PeticionCrearDto;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.time.LocalDate;
import java.util.Optional;

public interface PeticionService {
    Page<Peticion> listar(Pageable pageable);

    Page<Peticion> listarActivos(Pageable pageable);

    Page<Peticion> listarVencidos(LocalDate now, Pageable pageable);


    long nPrestamosActivos(Long id);

    Optional<Peticion> buscarPorId(Long id);
    Peticion crear(PeticionCrearDto datos);
//    Peticion modificar(Long id, PeticionCrearDto datos);
    Peticion devolver(Long id);
    
    Page<Libro> listarActivosPorSocio(String socio, Pageable pageable);
}
