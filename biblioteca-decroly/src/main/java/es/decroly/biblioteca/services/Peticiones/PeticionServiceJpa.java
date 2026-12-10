package es.decroly.biblioteca.services.Peticiones;

import es.decroly.biblioteca.config.BibliotecaProperties;
import es.decroly.biblioteca.domain.Libro;
import es.decroly.biblioteca.domain.Peticion;
import es.decroly.biblioteca.dto.Peticiones.PeticionCrearDto;
import es.decroly.biblioteca.exceptions.ConflictoException;
import es.decroly.biblioteca.exceptions.RecursoNoEncontradoException;
import es.decroly.biblioteca.repositories.PeticionRepository;
import es.decroly.biblioteca.services.libro.LibroService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class PeticionServiceJpa implements PeticionService {

    
    private final BibliotecaProperties bibliotecaProperties;
    private final PeticionRepository peticionRepository;
    private final LibroService libroService;

    @Override
    public Page<Peticion> listar() {
        return peticionRepository.findAll();
    }

    @Override
    public Page<Peticion> listarActivos(Pageable pageable) {
        return peticionRepository.findByFechaDevolucionIsNull(pageable);
    }

    @Override
    public Page<Peticion> listarVencidos(LocalDate now, Pageable pageable) {
        return peticionRepository.findPeticionesVencidas(LocalDate.now(), pageable);
    }

    @Override
    public long nPrestamosActivos(Long id){
        return peticionRepository.contarPrestamosActivosPorLibro(id);
    }


    @Override
    public Optional<Peticion> buscarPorId(Long id) {
        return peticionRepository.findById(id);
    }

    @Override
    public Peticion crear(@Valid PeticionCrearDto datos) {
        Libro l = libroService.buscarPorId(datos.libroId());
        if(l != null){
            Peticion peticion = new Peticion();
            peticion.setLibro(l);
            peticion.setNombreSocio(datos.nombreSocio());

//            // Calcular fechaDevolucionPrevista usando diasPrestamo de application.properties
//            if (datos.nombreSocio() != null) {
//                peticion.setFechaDevolucionPrevista(datos.nombreSocio().plusDays(bibliotecaProperties.diasPrestamo()));
//            }

            for(Peticion pL : peticionRepository.findAll()){
                if(pL.getLibro() != null){
                    l = pL.getLibro();
                }
            }
            l.setEjemplares(l.getEjemplares() + 1);
            
            return peticionRepository.save(peticion);
        }

        return null;
    }

    @Override
    public Peticion modificar(Long id, @Valid PeticionCrearDto datos) {
        Optional<Peticion> peticion = buscarPorId(id);
        Libro l = libroService.buscarPorId(datos.libroId());
        
        if(peticion.isPresent()) {
            peticion.get().setLibro(l);
            peticion.get().setNombreSocio(datos.nombreSocio());

            // Calcular fechaDevolucionPrevista usando diasPrestamo de application.properties
//            if (datos.fechaPrestamo() != null) {
//                peticion.get().setFechaDevolucionPrevista(datos.fechaPrestamo().plusDays(bibliotecaProperties.diasPrestamo()));
//            }else{
//                throw new ConflictoException("No existe tal petición");
//            }

            Peticion p = peticion.get();

            return peticionRepository.save(p);

        }else{
            throw new RecursoNoEncontradoException("No se pudo encontrar la petición definida");
        }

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
                
                Libro l = null;
                
                for(Peticion pL : peticionRepository.findAll()){
                    if(pL.getLibro() != null){
                        l = pL.getLibro();
                    }
                }
                
                if(l != null){
                    l.setEjemplares(l.getEjemplares() - 1);
                }

            }else{
                throw new ConflictoException("Existe un conflicto, esta petición ya finalizó el día " + p.getFechaDevolucion().getDayOfWeek() + ", de " + p.getFechaDevolucion().getMonth());
            }


        }else{
            throw new RecursoNoEncontradoException("El id insertado (" + id + "), no pertenece a ninguna petición existente");
//            throw new PeticionIncorrectaException("Por la misma razón de arriba, pero otra excepción, nada más porque sí");
        }
    }
}
