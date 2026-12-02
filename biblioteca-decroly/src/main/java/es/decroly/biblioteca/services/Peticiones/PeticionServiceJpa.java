package es.decroly.biblioteca.services.Peticiones;

import es.decroly.biblioteca.config.BibliotecaProperties;
import es.decroly.biblioteca.domain.Peticion;
import es.decroly.biblioteca.dto.Peticiones.PeticionCrearDto;
import es.decroly.biblioteca.dto.Peticiones.PeticionDto;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class PeticionServiceJpa implements PeticionService {

    private final BibliotecaProperties bibliotecaProperties;

    @Override
    public List<PeticionDto> listar() {
        return null;
    }

    @Override
    public PeticionDto buscarPorId(Long id) {
        return null;
    }

    @Override
    public PeticionDto crear(PeticionCrearDto datos) {
        Peticion peticion = new Peticion();
        peticion.setLibro(datos.libro());
        peticion.setNombreSocio(datos.nombreSocio());
        peticion.setFechaPrestamo(datos.fechaPrestamo());

        // Calcular fechaDevolucionPrevista usando diasPrestamo de application.properties
        if (datos.fechaPrestamo() != null) {
            peticion.setFechaDevolucionPrevista(datos.fechaPrestamo().plusDays(bibliotecaProperties.diasPrestamo()));
        }

        return null;
    }

    @Override
    public PeticionDto modificar(Long id, PeticionCrearDto datos) {
        return null;
    }

    @Override
    public void borrar(Long id) {
    }
}
