package es.decroly.biblioteca.services.Peticiones;

import es.decroly.biblioteca.config.BibliotecaProperties;
import es.decroly.biblioteca.domain.Libro;
import es.decroly.biblioteca.domain.Peticion;
import es.decroly.biblioteca.dto.Paginado.PaginaDto;
import es.decroly.biblioteca.dto.Peticiones.PeticionCrearDto;
import es.decroly.biblioteca.exceptions.ConflictoException;
import es.decroly.biblioteca.exceptions.RecursoNoEncontradoException;
import es.decroly.biblioteca.repositories.LibroRepository;
import es.decroly.biblioteca.repositories.PeticionRepository;
import es.decroly.biblioteca.services.libro.LibroService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class PeticionServiceJpa implements PeticionService {

    
    private final BibliotecaProperties bibliotecaProperties;
    private final PeticionRepository peticionRepository;
    private final LibroService libroService;

    private final LibroRepository libroRepository;

    @Override
    public PaginaDto<Peticion> listar(Pageable pageable) {
        return PaginaDto.desde(peticionRepository.findAll(pageable));
    }

    @Override
    public PaginaDto<Peticion> listarActivos(Pageable pageable) {
        return PaginaDto.desde(peticionRepository.findByFechaDevolucionIsNull(pageable));
    }

    @Override
    public PaginaDto<Peticion> listarVencidos(LocalDate now, Pageable pageable) {
        return PaginaDto.desde(peticionRepository.findPeticionesVencidas(now, pageable));
    }

    @Override
    public long nPrestamosActivos(Long id){
        return peticionRepository.contarPrestamosActivosPorLibro(id);
    }


    @Override
    public Optional<Peticion> buscarPorId(Long id) {
        return peticionRepository.findById(id);
    }

//    @Override
//    public Peticion crear(@Valid PeticionCrearDto datos) {
//        Libro l = libroService.buscarPorId(datos.libroId());
//        if(l != null){
//            Peticion peticion = new Peticion();
//            peticion.setLibro(l);
//            peticion.setNombreSocio(datos.nombreSocio());
//
////            // Calcular fechaDevolucionPrevista usando diasPrestamo de application.properties
////            if (datos.nombreSocio() != null) {
////                peticion.setFechaDevolucionPrevista(datos.nombreSocio().plusDays(bibliotecaProperties.diasPrestamo()));
////            }
//
//            for(Peticion pL : peticionRepository.findAll()){
//                if(pL.getLibro() != null){
//                    l = pL.getLibro();
//                }
//            }
//            l.setEjemplares(l.getEjemplares() + 1);
//
//            return peticionRepository.save(peticion);
//        }
//
//        return null;
//    }

@Override
@Transactional
public Peticion crear(@Valid PeticionCrearDto datos) {

    // Comprobar que existe el libro (404)
    Libro libro = libroRepository.findById(datos.libroId())
            .orElseThrow(() ->
                    new RecursoNoEncontradoException("No existe el libro indicado")
            );

    // Comprobar que hay ejemplares disponibles (409)
    if (libro.getDisponibles() <= 0) {
        throw new ConflictoException("No quedan ejemplares disponibles");
    }

    // Contar préstamos activos del socio
    int prestamosActivos =
            peticionRepository.countByNombreSocioIgnoreCaseAndFechaDevolucionIsNull(
                    datos.nombreSocio()
            );

    // Comprobar límite de préstamos (409)
    if (prestamosActivos >= bibliotecaProperties.maxPrestamos()) {
        throw new ConflictoException(
                "El socio ha alcanzado el límite de préstamos activos"
        );
    }

    // Crear el préstamo
    Peticion peticion = new Peticion();

    peticion.setLibro(libro);
    peticion.setNombreSocio(datos.nombreSocio());
    peticion.setFechaPrestamo(LocalDate.now());
    peticion.setFechaDevolucionPrevista(
            LocalDate.now().plusDays(bibliotecaProperties.diasPrestamo())
    );
    peticion.setFechaDevolucion(null);

    // Reducir ejemplares disponibles
    libro.setDisponibles(libro.getDisponibles() - 1);

    libroRepository.save(libro);

    return peticionRepository.save(peticion);
}

//    @Override
//    public Peticion modificar(Long id, @Valid PeticionCrearDto datos) {
//        Optional<Peticion> peticion = buscarPorId(id);
//        Libro l = libroService.buscarPorId(datos.libroId());
//
//        if(peticion.isPresent()) {
//            peticion.get().setLibro(l);
//            peticion.get().setNombreSocio(datos.nombreSocio());
//
//            // Calcular fechaDevolucionPrevista usando diasPrestamo de application.properties
////            if (datos.fechaPrestamo() != null) {
////                peticion.get().setFechaDevolucionPrevista(datos.fechaPrestamo().plusDays(bibliotecaProperties.diasPrestamo()));
////            }else{
////                throw new ConflictoException("No existe tal petición");
////            }
//
//            Peticion p = peticion.get();
//
//            return peticionRepository.save(p);
//
//        }else{
//            throw new RecursoNoEncontradoException("No se pudo encontrar la petición definida");
//        }
//
//    }

//    @Override
//    public Peticion devolver(Long id) {
//        Optional<Peticion> peticion = peticionRepository.findById(id);
//
//        boolean exists = peticionRepository.existsById(id);
//
//        if(exists && peticion.isPresent()){
//            Peticion p = peticion.get();
//
//            if(p.getFechaDevolucion() == null){
//                p.setFechaDevolucion(LocalDate.now());
//
//                peticionRepository.save(p);
//
//                Libro l = null;
//
//                for(Peticion pL : peticionRepository.findAll()){
//                    if(pL.getLibro() != null){
//                        l = pL.getLibro();
//                    }
//                }
//
//                if(l != null){
//                    l.setEjemplares(l.getEjemplares() - 1);
//                }
//
//            }else{
//                throw new ConflictoException("Existe un conflicto, esta petición ya finalizó el día " + p.getFechaDevolucion().getDayOfWeek() + ", de " + p.getFechaDevolucion().getMonth());
//            }
//
//
//        }else{
//            throw new RecursoNoEncontradoException("El id insertado (" + id + "), no pertenece a ninguna petición existente");
////            throw new PeticionIncorrectaException("Por la misma razón de arriba, pero otra excepción, nada más porque sí");
//        }
//    }

@Override
@Transactional
public Peticion devolver(Long id) {

    // Buscar préstamo (404)
    Peticion p = peticionRepository.findById(id)
            .orElseThrow(() ->
                    new RecursoNoEncontradoException(
                            "No existe el préstamo con ID: " + id
                    )
            );

    // Comprobar que todavía está activo (409)
    if (p.getFechaDevolucion() != null) {
        throw new ConflictoException(
                "Este préstamo ya ha sido devuelto"
        );
    }

    // Registrar devolución
    p.setFechaDevolucion(LocalDate.now());

    // Recuperar el libro asociado al préstamo
    Libro libro = p.getLibro();

    // Aumentar ejemplares disponibles
    libro.setDisponibles(libro.getDisponibles() + 1);

    libroRepository.save(libro);

    return peticionRepository.save(p);
}

    @Override
    public PaginaDto<Libro> listarActivosPorSocio(String socio, Pageable pageable) {
        return PaginaDto.desde(peticionRepository.librosActivosPorSocio(socio, pageable));
    }
}
