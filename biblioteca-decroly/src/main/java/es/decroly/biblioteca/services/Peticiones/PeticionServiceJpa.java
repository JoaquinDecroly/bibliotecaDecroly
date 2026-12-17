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

/**
 * Implementación JPA de la gestión de préstamos de libros.
 *
 * <p>Coordina la creación y devolución de préstamos con la disponibilidad de los
 * ejemplares, el límite de préstamos por socio y las consultas de vencimiento.
 * Las operaciones de préstamo y devolución están protegidas por transacciones para
 * mantener la consistencia de las entidades relacionadas.</p>
 *
 * @author Equipo de desarrollo de Biblioteca Decroly
 * @version 1.0
 * @see es.decroly.biblioteca.services.Peticiones.PeticionService
 */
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

@Override
@Transactional
public Peticion crear(@Valid PeticionCrearDto datos) {

    Libro libro = libroRepository.findById(datos.libroId())
            .orElseThrow(() ->
                    new RecursoNoEncontradoException("No existe el libro indicado")
            );

    if (libro.getDisponibles() <= 0) {
        throw new ConflictoException("No quedan ejemplares disponibles");
    }

    int prestamosActivos =
            peticionRepository.countByNombreSocioIgnoreCaseAndFechaDevolucionIsNull(
                    datos.nombreSocio()
            );

    if (prestamosActivos >= bibliotecaProperties.maxPrestamos()) {
        throw new ConflictoException(
                "El socio ha alcanzado el límite de préstamos activos"
        );
    }

    Peticion peticion = new Peticion();

    peticion.setLibro(libro);
    peticion.setNombreSocio(datos.nombreSocio());
    peticion.setFechaPrestamo(LocalDate.now());
    peticion.setFechaDevolucionPrevista(
            LocalDate.now().plusDays(bibliotecaProperties.diasPrestamo())
    );
    peticion.setFechaDevolucion(null);

    libro.setDisponibles(libro.getDisponibles() - 1);

    libroRepository.save(libro);

    return peticionRepository.save(peticion);
}

@Override
@Transactional
public Peticion devolver(Long id) {

    Peticion p = peticionRepository.findById(id)
            .orElseThrow(() ->
                    new RecursoNoEncontradoException(
                            "No existe el préstamo con ID: " + id
                    )
            );

    if (p.getFechaDevolucion() != null) {
        throw new ConflictoException(
                "Este préstamo ya ha sido devuelto"
        );
    }

    p.setFechaDevolucion(LocalDate.now());

    Libro libro = p.getLibro();

    libro.setDisponibles(libro.getDisponibles() + 1);

    libroRepository.save(libro);

    return peticionRepository.save(p);
}

    @Override
    public PaginaDto<Libro> listarActivosPorSocio(String socio, Pageable pageable) {
        return PaginaDto.desde(peticionRepository.librosActivosPorSocio(socio, pageable));
    }

    /**
     * Modifica los datos principales de un préstamo existente.
     *
     * @param id identificador del préstamo
     * @param datos nuevos datos
     * @return préstamo actualizado
     */
    @Override
    public Peticion modificar(Long id, @Valid PeticionCrearDto datos) {
        Peticion peticion = peticionRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException(
                        "No existe el préstamo con ID: " + id));
        Libro libro = libroRepository.findById(datos.libroId())
                .orElseThrow(() -> new RecursoNoEncontradoException(
                        "No existe el libro indicado"));
        peticion.setLibro(libro);
        peticion.setNombreSocio(datos.nombreSocio());
        peticion.setFechaDevolucionPrevista(
                peticion.getFechaPrestamo().plusDays(bibliotecaProperties.diasPrestamo()));
        return peticionRepository.save(peticion);
    }
}
