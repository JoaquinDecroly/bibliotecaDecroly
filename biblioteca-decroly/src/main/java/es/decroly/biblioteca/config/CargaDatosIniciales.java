package es.decroly.biblioteca.config;

import es.decroly.biblioteca.domain.Categoria;
import es.decroly.biblioteca.domain.Libro;
import es.decroly.biblioteca.domain.Peticion;
import es.decroly.biblioteca.repositories.CategoriaRepository;
import es.decroly.biblioteca.repositories.LibroRepository;
import es.decroly.biblioteca.repositories.PeticionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Inicializador que carga datos de ejemplo al arrancar la aplicación.
 *
 * <p>Implementa {@link org.springframework.boot.CommandLineRunner} y comprueba
 * si las tablas de categorías, libros y préstamos están vacías. Si lo están,
 * crea un conjunto inicial coherente para facilitar el desarrollo y las pruebas.
 * No reemplaza ni elimina datos existentes.</p>
 *
 * @author Equipo de desarrollo de Biblioteca Decroly
 * @version 1.0
 */
@Component
@RequiredArgsConstructor
public class CargaDatosIniciales implements CommandLineRunner {

    private final CategoriaRepository categoriaRepository;
    private final LibroRepository libroRepository;
    private final PeticionRepository peticionRepository;
    private final BibliotecaProperties bibliotecaProperties;

    @Override
    public void run(String... args) {

        if (categoriaRepository.count() > 0 ||
                libroRepository.count() > 0 ||
                peticionRepository.count() > 0) {
            return;
        }

        Categoria c1 = new Categoria("Novela", "Libros de novela");
        Categoria c2 = new Categoria("Historia", "Libros de historia");
        Categoria c3 = new Categoria("Tecnología", "Libros tecnológicos");

        categoriaRepository.saveAll(List.of(c1, c2, c3));

        List<Libro> libros = new ArrayList<>();

        libros.add(crearLibro("9788437604947", "Cien años de soledad",
                "Gabriel García Márquez", 1967, 2, c1));

        libros.add(crearLibro("9788491050292", "Don Quijote",
                "Miguel de Cervantes", 1605, 2, c1));

        libros.add(crearLibro("9788497593793", "Historia de España",
                "Fernando García", 2010, 2, c2));

        libros.add(crearLibro("9788408157000", "Historia universal",
                "Juan Pérez", 2015, 2, c2));

        libros.add(crearLibro("9780132350884", "Clean Code",
                "Robert Martin", 2008, 2, c3));

        libros.add(crearLibro("9780134685991", "Effective Java",
                "Joshua Bloch", 2018, 2, c3));

        libroRepository.saveAll(libros);

        LocalDate hoy = LocalDate.now();
        int dias = bibliotecaProperties.diasPrestamo();

        Peticion p1 = crearPeticion(
                libros.get(0),
                "Lucía Pérez",
                hoy.minusDays(dias + 10),
                hoy.minusDays(dias + 10).plusDays(dias),
                null
        );

        Peticion p2 = crearPeticion(
                libros.get(1),
                "Carlos López",
                hoy.minusDays(20),
                hoy.minusDays(5),
                hoy.minusDays(3)
        );

        Peticion p3 = crearPeticion(
                libros.get(2),
                "Ana García",
                hoy.minusDays(2),
                hoy.minusDays(2).plusDays(dias),
                null
        );

        libros.get(0).setDisponibles(1);
        libros.get(2).setDisponibles(1);

        libroRepository.saveAll(libros);
        peticionRepository.saveAll(List.of(p1, p2, p3));
    }

    private Libro crearLibro(
            String isbn,
            String titulo,
            String autor,
            int anio,
            int ejemplares,
            Categoria categoria) {

        Libro libro = new Libro();

        libro.setIsbn(isbn);
        libro.setTitulo(titulo);
        libro.setAutor(autor);
        libro.setAnioPublicacion(anio);
        libro.setEjemplares(ejemplares);
        libro.setDisponibles(ejemplares);
        libro.setCategoria(categoria);

        return libro;
    }

    private Peticion crearPeticion(
            Libro libro,
            String socio,
            LocalDate fechaPrestamo,
            LocalDate fechaPrevista,
            LocalDate fechaDevolucion) {

        Peticion p = new Peticion();

        p.setLibro(libro);
        p.setNombreSocio(socio);
        p.setFechaPrestamo(fechaPrestamo);
        p.setFechaDevolucionPrevista(fechaPrevista);
        p.setFechaDevolucion(fechaDevolucion);

        return p;
    }
}