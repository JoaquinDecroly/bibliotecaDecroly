# 🧠 services

Lógica de negocio. Los servicios están organizados en subpaquetes por entidad, cada uno con su **interfaz** y su **implementación JPA**.

```mermaid
flowchart TD
    I["Interfaz (declara métodos)"]
    J["Implementación JPA (usa Repository)"]
    R["JpaRepository (acceso a BD)"]
    I -->|"implementa"| J
    J -->|"usa"| R
```

Los servicios usan **Jakarta Validation** para validar los DTOs y lanzan excepciones personalizadas cuando algo falla.

## 📦 Estructura de servicios

| Subpaquete | Interfaz | Implementación |
|---|---|---|
| `libro/` | `LibroService` | `LibroServiceJpa` |
| `categoria/` | `CategoriaService` | `CategoriaServiceJpa` |
| `Peticiones/` | `PeticionService` | `PeticionServiceJpa` |
| `Biblioteca/` | `BibliotecaService` | `BibliotecaServiceBase` |

## 📖 libro/ - LibroService

**Interfaz:** Declara métodos para gestionar libros.

| Método | Descripción |
|---|---|
| `listarLibros()` | Lista todos los libros |
| `buscarPorId(id)` | Busca un libro por id |
| `prestamosActivos(id)` | Cuenta préstamos activos de un libro |
| `listarLibrosDisponibles(disponibles, pageable)` | Lista libros disponibles con paginación |
| `listarLibrosDeAutor(autor, pageable)` | Lista libros por autor (ignora mayúsculas) con paginación |
| `listarLibrosPorTexto(texto, pageable)` | Lista libros por texto en título o autor con paginación |
| `listarLibrosPorCategoriaId(categoriaId, pageable)` | Lista libros de una categoría con paginación |
| `listarTodos(pageable)` | Lista todos los libros con paginación |
| `listarLibrosVencidos(pageable)` | Lista libros con préstamos vencidos |
| `crear(dto)` | Crea un nuevo libro |
| `modificar(id, dto)` | Modifica un libro existente |
| `eliminar(id)` | Elimina un libro |
| `existeISBN(isbn, id)` | Comprueba si existe un ISBN (para validación) |
| `buscarTextoCoincidenteAutorOtitulo(texto, pageable)` | Busca texto coincidente en autor o título |

**Implementación:** `LibroServiceJpa` usa `LibroRepository` para acceder a la base de datos. Valida los datos con Jakarta Validation y comprueba unicidad de ISBN.

## 🏷️ categoria/ - CategoriaService

**Interfaz:** Declara métodos para gestionar categorías.

| Método | Descripción |
|---|---|
| `listarCategorias()` | Lista todas las categorías |
| `buscarPorId(id)` | Busca una categoría por id |
| `existePorId(id)` | Comprueba si existe una categoría |
| `obtenerLibrosDeCategoria(id, pageable)` | Lista libros de una categoría con paginación |
| `crear(dto)` | Crea una nueva categoría |
| `modificar(id, dto)` | Modifica una categoría |
| `eliminar(id)` | Elimina una categoría |
| `buscarNombreODescripcion(texto, pageable)` | Busca por nombre o descripción con paginación |
| `trasladar(origen, destino, todos, idLibro)` | Traslada libros de una categoría a otra |

**Implementación:** `CategoriaServiceJpa` usa `CategoriaRepository` y `LibroRepository`. Valida los datos y comprueba unicidad de nombre.

## 📋 Peticiones/ - PeticionService

**Interfaz:** Declara métodos para gestionar préstamos (peticiones).

| Método | Descripción |
|---|---|
| `listar(pageable)` | Lista todas las peticiones con paginación |
| `listarActivos(pageable)` | Lista préstamos activos (sin devolver) con paginación |
| `listarVencidos(fecha, pageable)` | Lista préstamos vencidos con paginación |
| `nPrestamosActivos(id)` | Cuenta préstamos activos de un socio |
| `buscarPorId(id)` | Busca una petición por id |
| `crear(datos)` | Crea un nuevo préstamo |
| `devolver(id)` | Registra la devolución de un préstamo |
| `listarActivosPorSocio(socio, pageable)` | Lista libros activos de un socio con paginación |

**Implementación:** `PeticionServiceJpa` usa `PeticionRepository`, `LibroRepository` y `LibroService`. Gestiona la lógica de préstamos:
- Al crear: verifica que el libro tenga ejemplares disponibles y que el socio no exceda el máximo de préstamos
- Al devolver: incrementa los ejemplares disponibles del libro
- Calcula la fecha de devolución prevista según `biblioteca.dias-prestamo`

## 🏛️ Biblioteca/ - BibliotecaService

**Interfaz:** Declara métodos para la información general de la biblioteca.

| Método | Descripción |
|---|---|
| `obtenerInfoBiblio()` | Devuelve nombre, máximo de préstamos y días de préstamo |

**Implementación:** `BibliotecaServiceBase` lee `BibliotecaProperties` (configurado con `@ConfigurationProperties`) y devuelve un `BibliotecaInfoDto`.

## 🏷️ Anotaciones usadas

```java
// @Service             -> Spring crea el servicio y lo inyecta en los controllers
// @Transactional       -> Asegura que las operaciones se ejecutan en una transacción
// @Valid               -> Activa la validación de Jakarta Validation en el DTO
// @RequiredArgsConstructor -> Lombok crea el constructor con los atributos final
```

## 📄 Validación

La validación se hace con **Jakarta Validation** en los DTOs (`@NotBlank`, `@Size`, `@Pattern`, `@Min`, `@NotNull`) y anotaciones personalizadas (`@AnioActual`, `@FechaDevolucionPrevista`). Si los datos no son válidos salta un **400 Bad Request**; si el ISBN o el nombre están repetidos, un **409 Conflict**.

## 📄 Paginación

Los métodos de servicio que devuelven resultados paginados devuelven `PaginaDto<T>` directamente. Los repositorios JPA también devuelven `PaginaDto<T>` en lugar de `Page<T>` de Spring Data. Los controllers construyen el `PaginaDto` final mapeando el contenido (por ejemplo, de entidades a DTOs de respuesta).

```java
// En el repositorio: devuelve PaginaDto<T>
PaginaDto<Libro> findByAutorContainingIgnoreCase(String autor, Pageable pageable);

// En el servicio: devuelve PaginaDto<T>
PaginaDto<Libro> listarLibrosDeAutor(String autor, Pageable pageable);

// En el controller: construye PaginaDto<T> mapeando el contenido
return new PaginaDto<>(
        libros.contenido().stream().map(this::convertirADto).toList(),
        libros.pagina(),
        libros.tamano(),
        libros.totalElementos(),
        libros.totalPaginas()
);
```

📄 Documentación completa en el [README principal](../../../../../../../README.md)
