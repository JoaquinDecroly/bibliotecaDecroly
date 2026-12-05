package es.decroly.biblioteca.services.Peticiones;

import es.decroly.biblioteca.config.BibliotecaProperties;
import es.decroly.biblioteca.domain.Peticion;
import es.decroly.biblioteca.dto.Peticiones.PeticionCrearDto;
import es.decroly.biblioteca.exceptions.ConflictoException;
import es.decroly.biblioteca.exceptions.RecursoNoEncontradoException;
import es.decroly.biblioteca.repositories.PeticionRepository;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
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
    public List<Peticion> listarActivos() {
        return peticionRepository.findByFechaDevolucionIsNull();
    }

    @Override
    public List<Peticion> listarVencidos() {
        return peticionRepository.findPeticionsByFechaDevolucionPrevistaIsGreaterThanAndFechaDevolucion();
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
    public void devolver(Long id) {
        Optional<Peticion> peticion = peticionRepository.findById(id);

        boolean exists = peticionRepository.existsById(id);
        
        if(exists && peticion.isPresent()){
            Peticion p = peticion.get();
            
            if(p.getFechaDevolucion() == null){
                p.setFechaDevolucion(LocalDate.now());

                peticionRepository.save(p);
                
            }else{
                throw new ConflictoException("Existe un conflicto, esta petición ya finalizó el día " + p.getFechaDevolucion().getDayOfWeek() + ", de " + p.getFechaDevolucion().getMonth());
            }


        }else{
            throw new RecursoNoEncontradoException("El id insertado (" + id + "), no pertenece a ninguna petición existente");
//            throw new PeticionIncorrectaException("Por la misma razón de arriba, pero otra excepción, nada más porque sí");
        }
    }
}
