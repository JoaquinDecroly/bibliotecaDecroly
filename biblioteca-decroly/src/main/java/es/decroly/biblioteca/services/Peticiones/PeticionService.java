package es.decroly.biblioteca.services.Peticiones;

import es.decroly.biblioteca.dto.Peticiones.PeticionCrearDto;
import es.decroly.biblioteca.dto.Peticiones.PeticionDto;

import java.util.List;

public interface PeticionService {
    List<PeticionDto> listar();
    PeticionDto buscarPorId(Long id);
    PeticionDto crear(PeticionCrearDto datos);
    PeticionDto modificar(Long id, PeticionCrearDto datos);
    void borrar(Long id);
}
