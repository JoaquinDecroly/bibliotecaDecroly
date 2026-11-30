package es.decroly.biblioteca.services.libro;

import es.decroly.biblioteca.domain.Libro;
import es.decroly.biblioteca.dto.Libro.LibroPeticionDto;

import java.util.List;

public class LibroServiceJpa implements LibroService {
    @Override
    public List<Libro> listarLibros() {
        return List.of();
    }

    @Override
    public Libro buscarPorId(Long id) {
        return null;
    }

    @Override
    public List<Libro> listarLibrosDisponibles() {
        return List.of();
    }

    @Override
    public List<Libro> obtenerLibrosDeCategoria(Long id) {
        return List.of();
    }

    @Override
    public List<Libro> listarLibrosDeAutor(String autor) {
        return List.of();
    }

    @Override
    public Libro crear(LibroPeticionDto libro) {
        return null;
    }

    @Override
    public Libro modificar(Long id, LibroPeticionDto libro) {
        return null;
    }

    @Override
    public void eliminar(Long id) {

    }
}
