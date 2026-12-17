package es.decroly.biblioteca.services;

import es.decroly.biblioteca.domain.Categoria;
import es.decroly.biblioteca.domain.Libro;
import es.decroly.biblioteca.dto.Libro.LibroCrearDto;
import es.decroly.biblioteca.dto.Libro.LibroDto;
import es.decroly.biblioteca.exceptions.ConflictoException;
import es.decroly.biblioteca.exceptions.PeticionIncorrectaException;
import es.decroly.biblioteca.exceptions.RecursoNoEncontradoException;
import es.decroly.biblioteca.repositories.CategoriaRepository;
import es.decroly.biblioteca.repositories.LibroRepository;
import es.decroly.biblioteca.repositories.PeticionRepository;
import es.decroly.biblioteca.services.libro.LibroServiceJpa;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class LibroServiceJpaTest {

    @Mock
    private LibroRepository libroRepository;
    @Mock
    private CategoriaRepository categoriaRepository;
    @Mock
    private PeticionRepository peticionRepository;

    private LibroServiceJpa servicio;
    private Categoria categoria;

    @BeforeEach
    void setUp() {
        servicio = new LibroServiceJpa(libroRepository, categoriaRepository, peticionRepository);
        categoria = new Categoria("Tecnología", null);
        categoria.setId(1L);
    }

    @Test
    void crearInicializaDisponiblesConEjemplares() {
        when(libroRepository.existsByIsbn("9781234567890")).thenReturn(false);
        when(categoriaRepository.findById(1L)).thenReturn(Optional.of(categoria));
        when(libroRepository.save(any(Libro.class))).thenAnswer(invocation -> {
            Libro libro = invocation.getArgument(0);
            libro.setId(41L);
            return libro;
        });

        Libro creado = servicio.crear(crearDto("9781234567890", "Título", "Autor", 2020, 3));

        assertEquals(41L, creado.getId());
        assertEquals(3, creado.getEjemplares());
        assertEquals(3, creado.getDisponibles());
    }

    @Test
    void crearRechazaIsbnInvalido() {
        assertThrows(PeticionIncorrectaException.class,
                () -> servicio.crear(crearDto("123", "Título", "Autor", 2020, 1)));
        assertThrows(PeticionIncorrectaException.class,
                () -> servicio.crear(crearDto("97812345678AB", "Título", "Autor", 2020, 1)));
    }

    @Test
    void crearRechazaIsbnDuplicado() {
        when(libroRepository.existsByIsbn("9780156013925")).thenReturn(true);

        assertThrows(ConflictoException.class,
                () -> servicio.crear(crearDto("9780156013925", "Título", "Autor", 2020, 1)));
    }

    @Test
    void crearRechazaDatosObligatoriosInvalidos() {
        assertThrows(PeticionIncorrectaException.class,
                () -> servicio.crear(crearDto("9781234567890", " ", "Autor", 2020, 1)));
        assertThrows(PeticionIncorrectaException.class,
                () -> servicio.crear(crearDto("9781234567890", "Título", "", 2020, 1)));
        assertThrows(PeticionIncorrectaException.class,
                () -> servicio.crear(crearDto("9781234567890", "Título", "Autor", 2020, 0)));
        assertThrows(PeticionIncorrectaException.class, () -> servicio.crear(null));
    }

    @Test
    void crearRechazaCategoriaInexistente() {
        when(libroRepository.existsByIsbn("9781234567890")).thenReturn(false);
        when(categoriaRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(RecursoNoEncontradoException.class,
                () -> servicio.crear(crearDto("9781234567890", "Título", "Autor", 2020, 1, 99L)));
    }

    @Test
    void modificarRecalculaDisponiblesSinPrestamosActivos() {
        Libro existente = crearLibro(1L, "9780156013925");
        when(libroRepository.findById(1L)).thenReturn(Optional.of(existente));
        when(libroRepository.existsByIsbnAndIdNot("9781234567890", 1L)).thenReturn(false);
        when(peticionRepository.contarPrestamosActivosPorLibro(1L)).thenReturn(0);
        when(categoriaRepository.findById(1L)).thenReturn(Optional.of(categoria));
        when(libroRepository.save(any(Libro.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Libro modificado = servicio.modificar(1L,
                new LibroDto("9781234567890", "Título", "Autor", 2020, 5, 1L));

        assertEquals(5, modificado.getEjemplares());
        assertEquals(5, modificado.getDisponibles());
    }

    @Test
    void modificarPermiteMantenerElMismoIsbn() {
        Libro existente = crearLibro(2L, "9780156013925");
        when(libroRepository.findById(2L)).thenReturn(Optional.of(existente));
        when(libroRepository.existsByIsbnAndIdNot("9780156013925", 2L)).thenReturn(false);
        when(peticionRepository.contarPrestamosActivosPorLibro(2L)).thenReturn(0);
        when(categoriaRepository.findById(1L)).thenReturn(Optional.of(categoria));
        when(libroRepository.save(any(Libro.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Libro modificado = servicio.modificar(2L,
                new LibroDto("9780156013925", "Otro título", "Autor", 2020, 1, 1L));

        assertEquals("Otro título", modificado.getTitulo());
    }

    @Test
    void modificarRechazaIsbnDeOtroLibro() {
        Libro existente = crearLibro(1L, "9781234567890");
        when(libroRepository.findById(1L)).thenReturn(Optional.of(existente));
        when(libroRepository.existsByIsbnAndIdNot("9780156013925", 1L)).thenReturn(true);

        assertThrows(ConflictoException.class,
                () -> servicio.modificar(1L,
                        new LibroDto("9780156013925", "Título", "Autor", 2020, 1, 1L)));
    }

    @Test
    void modificarRechazaEjemplaresPorDebajoDePrestamosActivos() {
        Libro existente = crearLibro(1L, "9781234567890");
        when(libroRepository.findById(1L)).thenReturn(Optional.of(existente));
        when(libroRepository.existsByIsbnAndIdNot("9781234567890", 1L)).thenReturn(false);
        when(peticionRepository.contarPrestamosActivosPorLibro(1L)).thenReturn(2);

        assertThrows(ConflictoException.class,
                () -> servicio.modificar(1L,
                        new LibroDto("9781234567890", "Título", "Autor", 2020, 1, 1L)));
    }

    @Test
    void buscarEliminarYModificarInexistenteDevuelvenNotFound() {
        when(libroRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(RecursoNoEncontradoException.class, () -> servicio.buscarPorId(99L));
        assertThrows(RecursoNoEncontradoException.class, () -> servicio.eliminar(99L));
        assertThrows(RecursoNoEncontradoException.class,
                () -> servicio.modificar(99L,
                        new LibroDto("9781234567890", "Título", "Autor", 2020, 1, 1L)));
    }

    @Test
    void eliminarRechazaPrestamosActivos() {
        Libro existente = crearLibro(1L, "9781234567890");
        when(libroRepository.findById(1L)).thenReturn(Optional.of(existente));
        when(peticionRepository.contarPrestamosActivosPorLibro(1L)).thenReturn(1);

        assertThrows(ConflictoException.class, () -> servicio.eliminar(1L));
    }

    @Test
    void listarPorAutorYTextoDelegaEnRepositorio() {
        Libro libro = crearLibro(1L, "9781234567890");
        libro.setTitulo("El Hobbit");
        libro.setAutor("Tolkien");
        PageImpl<Libro> pagina = new PageImpl<>(List.of(libro));
        when(libroRepository.findByAutorContainingIgnoreCase("tolkien", Pageable.unpaged()))
                .thenReturn(pagina);
        when(libroRepository.findByTextoContainingIgnoreCase("hobbit", Pageable.unpaged()))
                .thenReturn(pagina);

        assertEquals(1, servicio.listarLibrosDeAutor("tolkien", Pageable.unpaged()).contenido().size());
        assertEquals(1, servicio.listarLibrosPorTexto("hobbit", Pageable.unpaged()).contenido().size());
    }

    private Libro crearLibro(Long id, String isbn) {
        Libro libro = new Libro();
        libro.setId(id);
        libro.setIsbn(isbn);
        libro.setTitulo("Título");
        libro.setAutor("Autor");
        libro.setAnioPublicacion(2020);
        libro.setEjemplares(1);
        libro.setDisponibles(1);
        libro.setCategoria(categoria);
        return libro;
    }

    private LibroCrearDto crearDto(String isbn, String titulo, String autor,
                                   int anio, int ejemplares) {
        return crearDto(isbn, titulo, autor, anio, ejemplares, 1L);
    }

    private LibroCrearDto crearDto(String isbn, String titulo, String autor,
                                   int anio, int ejemplares, Long categoriaId) {
        return new LibroCrearDto(isbn, titulo, autor, anio, ejemplares, categoriaId);
    }
}
