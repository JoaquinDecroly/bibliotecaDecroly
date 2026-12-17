package es.decroly.biblioteca.services;

import es.decroly.biblioteca.domain.Categoria;
import es.decroly.biblioteca.dto.Categoria.CategoriaCrearDto;
import es.decroly.biblioteca.exceptions.ConflictoException;
import es.decroly.biblioteca.exceptions.PeticionIncorrectaException;
import es.decroly.biblioteca.exceptions.RecursoNoEncontradoException;
import es.decroly.biblioteca.repositories.CategoriaRepository;
import es.decroly.biblioteca.repositories.LibroRepository;
import es.decroly.biblioteca.services.categoria.CategoriaServiceJpa;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CategoriaServiceJpaTest {

    @Mock
    private CategoriaRepository categoriaRepository;
    @Mock
    private LibroRepository libroRepository;

    private CategoriaServiceJpa servicio;

    @BeforeEach
    void setUp() {
        servicio = new CategoriaServiceJpa(libroRepository, categoriaRepository);
    }

    @Test
    void crearAsignaLosDatos() {
        Categoria guardada = new Categoria("Novela", "Ficción");
        guardada.setId(41L);
        when(categoriaRepository.existsByNombreIgnoreCase("Novela")).thenReturn(false);
        when(categoriaRepository.save(any(Categoria.class))).thenReturn(guardada);

        Categoria creada = servicio.crear(dto("Novela", "Ficción"));

        assertEquals(41L, creada.getId());
        assertEquals("Novela", creada.getNombre());
    }

    @Test
    void crearRechazaNombreInvalidoNuloOVacio() {
        assertThrows(PeticionIncorrectaException.class, () -> servicio.crear(dto(" ", null)));
        assertThrows(PeticionIncorrectaException.class, () -> servicio.crear(dto(null, null)));
        assertThrows(PeticionIncorrectaException.class, () -> servicio.crear(null));
    }

    @Test
    void crearRechazaNombreMuyLargo() {
        assertThrows(PeticionIncorrectaException.class,
                () -> servicio.crear(dto("a".repeat(51), null)));
    }

    @Test
    void crearRechazaNombreDuplicado() {
        when(categoriaRepository.existsByNombreIgnoreCase("Tecnología")).thenReturn(true);

        assertThrows(ConflictoException.class,
                () -> servicio.crear(dto("Tecnología", null)));
    }

    @Test
    void modificarMantieneId() {
        Categoria existente = new Categoria("Tecnología", "Antigua");
        existente.setId(1L);
        when(categoriaRepository.findById(1L)).thenReturn(Optional.of(existente));
        when(categoriaRepository.existsByNombreIgnoreCaseAndIdNot("Histórica", 1L)).thenReturn(false);
        when(categoriaRepository.save(any(Categoria.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Categoria actualizada = servicio.modificar(1L, dto("Histórica", "Nueva"));

        assertEquals(1L, actualizada.getId());
        assertEquals("Histórica", actualizada.getNombre());
    }

    @Test
    void modificarRechazaNombreDeOtraCategoria() {
        Categoria existente = new Categoria("Tecnología", null);
        existente.setId(1L);
        when(categoriaRepository.findById(1L)).thenReturn(Optional.of(existente));
        when(categoriaRepository.existsByNombreIgnoreCaseAndIdNot("Ficción", 1L)).thenReturn(true);

        assertThrows(ConflictoException.class,
                () -> servicio.modificar(1L, dto("Ficción", null)));
    }

    @Test
    void modificarCategoriaInexistenteDevuelveNotFound() {
        when(categoriaRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(RecursoNoEncontradoException.class,
                () -> servicio.modificar(99L, dto("Novela", null)));
    }

    @Test
    void buscarYEliminarCategoriaInexistente() {
        when(categoriaRepository.findById(99L)).thenReturn(Optional.empty());
        when(categoriaRepository.existsById(99L)).thenReturn(false);

        assertThrows(RecursoNoEncontradoException.class, () -> servicio.buscarPorId(99L));
        assertThrows(RecursoNoEncontradoException.class, () -> servicio.eliminar(99L));
    }

    @Test
    void eliminarRechazaCategoriaConLibros() {
        when(categoriaRepository.existsById(1L)).thenReturn(true);
        when(libroRepository.existsByCategoriaId(1L)).thenReturn(true);

        assertThrows(ConflictoException.class, () -> servicio.eliminar(1L));
    }

    @Test
    void listarCategoriasDelegaEnElRepositorio() {
        when(categoriaRepository.findAll(Pageable.unpaged()))
                .thenReturn(new PageImpl<>(java.util.List.of()));

        assertTrue(servicio.listarCategorias(Pageable.unpaged()).contenido().isEmpty());
    }

    private CategoriaCrearDto dto(String nombre, String descripcion) {
        return new CategoriaCrearDto(nombre, descripcion);
    }
}
