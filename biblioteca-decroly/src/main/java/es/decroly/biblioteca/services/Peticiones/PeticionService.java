package es.decroly.biblioteca.services.Peticiones;

import es.decroly.biblioteca.dto.Peticiones.PeticionDto;

import java.util.List;

public interface PeticionService {
    List<PeticionDto> listar();
    PeticionDto buscarPorId(Long id);
    PeticionDto crear(UserCrearDto datos);
    PeticionDto modificar(Long id, UserCrearDto datos);
    void borrar(Long id);
}
