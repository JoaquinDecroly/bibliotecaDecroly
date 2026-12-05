package es.decroly.biblioteca.services.Peticiones;

import es.decroly.biblioteca.domain.Peticion;
import es.decroly.biblioteca.dto.Peticiones.PeticionCrearDto;

import java.util.List;
import java.util.Optional;

public interface PeticionService {
    List<Peticion> listar();
    List<Peticion> listarActivos();
    List<Peticion> listarVencidos();
    Optional<Peticion> buscarPorId(Long id);
    Peticion crear(PeticionCrearDto datos);
    Peticion modificar(Long id, PeticionCrearDto datos);
    void devolver(Long id);
}
