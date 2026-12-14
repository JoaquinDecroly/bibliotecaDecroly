# 🗄️ repositories

Interfaces de repositorio JPA que proporcionan acceso a los datos en la base de datos. Extienden `JpaRepository` de Spring Data JPA, lo que da métodos CRUD básicos automáticamente.

| Repositorio | Entidad | ID |
|---|---|---|
| `CategoriaRepository` | `Categoria` | `Long` |
| `LibroRepository` | `Libro` | `Long` |
| `PeticionRepository` | `Peticion` | `Long` |

## 🏷️ CategoriaRepository

```java
public interface CategoriaRepository extends JpaRepository<Categoria, Long>
```

| Método | Descripción |
|---|---|
| `findDistinctByNombreContainingIgnoreCaseOrDescripcionContainingIgnoreCase(nombre, descripcion, pageable)` | Busca categorías por nombre o descripción (ignorando mayúsculas) con paginación |
| `existsByNombreIgnoreCase(nombre)` | Comprueba si existe una categoría con ese nombre (ignorando mayúsculas) |
| `existsByNombreIgnoreCaseAndIdNot(nombre, id)` | Comprueba si existe otra categoría con ese nombre (para validación al modificar) |

## 📖 LibroRepository

```java
public interface LibroRepository extends JpaRepository<Libro, Long>
```

| Método | Descripción |
|---|---|
| `findByCategoriaId(categoriaId)` | Busca un libro por su categoría (deprecated, usar `findByCategoria_Id`) |
| `existsByCategoriaId(categoriaId)` | Comprueba si existe algún libro con esa categoría |
| `existsByIsbn(isbn)` | Comprueba si existe un libro con ese ISBN |
| `existsByIsbnAndIdNot(isbn, id)` | Comprueba si existe otro libro con ese ISBN (para validación al modificar) |
| `findByCategoria_Id(categoriaId)` | Lista todos los libros de una categoría |
| `findByAutorContainingIgnoreCase(autor, pageable)` | Busca libros por autor (contiene, ignorando mayúsculas) con paginación |
| `findLibroByDisponiblesGreaterThan(disponibles, pageable)` | Busca libros con más de X ejemplares disponibles con paginación |
| `findAllByCategoriaId(categoriaId, pageable)` | Lista los libros de una categoría con paginación |
| `@Query findByTextoContainingIgnoreCase(texto, pageable)` | Busca libros por título o autor (contiene, ignorando mayúsculas) con paginación |

## 📋 PeticionRepository

```java
public interface PeticionRepository extends JpaRepository<Peticion, Long>
```

| Método | Descripción |
|---|---|
| `findByFechaDevolucionIsNull(pageable)` | Lista préstamos activos (sin fecha de devolución) con paginación |
| `@Query findPeticionesVencidas(fecha, pageable)` | Lista préstamos vencidos (sin devolver y fecha prevista pasada) con paginación |
| `@Query contarPrestamosActivosPorLibro(libroId)` | Cuenta préstamos activos de un libro específico |
| `countByNombreSocioIgnoreCaseAndFechaDevolucionIsNull(nombreSocio)` | Cuenta préstamos activos de un socio |
| `@Query librosActivosPorSocio(texto, pageable)` | Lista libros distintos que tiene prestados un socio (búsqueda por nombre) con paginación |

## 🏷️ Anotaciones Spring Data JPA usadas

```java
// @Repository          -> Indica que es un repositorio (opcional, Spring lo detecta)
// @Entity              -> Marca una clase como entidad JPA (en domain/)
// @Id                  -> Marca el campo como identificador primario
// @GeneratedValue      -> Indica que la BD genera el ID automáticamente
// @Query               -> Define una consulta JPQL personalizada
// @Param               -> Vincula un parámetro de método con la consulta
// @Transactional       -> Asegura que las operaciones se ejecutan en una transacción
```

## 📄 Paginación

Los métodos que devuelven resultados paginados devuelven `PaginaDto<T>` directamente en lugar de `Page<T>` de Spring Data. Aceptan un parámetro `Pageable` que permite:
- Paginar resultados (`page`, `size`)
- Ordenar (`sort`)
- Ejemplo: `Pageable.ofSize(10).withPage(0)` (primera página, 10 elementos)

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
