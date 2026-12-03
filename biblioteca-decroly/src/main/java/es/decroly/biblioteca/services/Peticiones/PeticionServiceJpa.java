package es.decroly.biblioteca.services.Peticiones;

import es.decroly.biblioteca.config.BibliotecaProperties;
import es.decroly.biblioteca.domain.Peticion;
import es.decroly.biblioteca.dto.Peticiones.PeticionCrearDto;
import es.decroly.biblioteca.exceptions.RecursoNoEncontradoException;
import es.decroly.biblioteca.repositories.PeticionRepository;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class PeticionServiceJpa implements PeticionService {

    private final BibliotecaProperties bibliotecaProperties;
    private final PeticionRepository peticionRepository;

    @Override
    public List<Peticion> listar() {
        return peticionRepository.findAll();
    }

    @Override
    public Optional<Peticion> buscarPorId(Long id) {
        return peticionRepository.findById(id);
    }

    @Override
    public Peticion crear(@Valid PeticionCrearDto datos) {
        Peticion peticion = new Peticion();
        peticion.setLibro(datos.libro());
        peticion.setNombreSocio(datos.nombreSocio());
        peticion.setFechaPrestamo(datos.fechaPrestamo());

        // Calcular fechaDevolucionPrevista usando diasPrestamo de application.properties
        if (datos.fechaPrestamo() != null) {
            peticion.setFechaDevolucionPrevista(datos.fechaPrestamo().plusDays(bibliotecaProperties.diasPrestamo()));
        }

        return peticionRepository.save(peticion);
    }

    @Override
    public Peticion modificar(Long id, @Valid PeticionCrearDto datos) {
        Optional<Peticion> peticion = buscarPorId(id);
        peticion.get().setLibro(datos.libro());
        peticion.get().setNombreSocio(datos.nombreSocio());
        peticion.get().setFechaPrestamo(datos.fechaPrestamo());

        // Calcular fechaDevolucionPrevista usando diasPrestamo de application.properties
        if (datos.fechaPrestamo() != null) {
            peticion.get().setFechaDevolucionPrevista(datos.fechaPrestamo().plusDays(bibliotecaProperties.diasPrestamo()));
        }
        
        return peticionRepository.save(peticion.get());

    }

    @Override
    public void borrar(Long id) {
        if(peticionRepository.existsById(id)){
            peticionRepository.deleteById(id);
        }else{
            throw new RecursoNoEncontradoException("El id insertado (" + id + "), no pertenece a ninguna petición existente");
//            throw new PeticionIncorrectaException("Por la misma razón de arriba, pero otra excepción, nada más porque sí");
        }
    }
}
