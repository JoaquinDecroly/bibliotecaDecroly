# 📨 dto

**DTO = Data Transfer Object.** Son los datos que el cliente envía en el **body** al crear (`POST`) o modificar (`PUT`), y los que la API devuelve en las respuestas.

¿Por qué no usar directamente `Libro` o `Categoria`? Porque el cliente **no debe mandar** ni el `id` (lo genera la BD) ni `disponibles` (lo controla la lógica de préstamos).

```
JSON del body → @RequestBody → DTO → Service → crea / modifica la entidad
```

Los DTOs están organizados en subpaquetes por entidad:

| Subpaquete | DTOs |
|---|---|
| `Categoria/` | `CategoriaCrearDto`, `CategoriaDto` |
| `Libro/` | `LibroCrearDto`, `LibroDto`, `LibroRespuestaDto`, `LibroVencido` |
| `Peticiones/` | `PeticionCrearDto`, `PeticionDto` |

## 🏷️ Categoria/

### CategoriaCrearDto

DTO para **crear** categorías. Tiene validaciones de Jakarta Validation.

| Campo | Tipo | Validaciones |
|---|---|---|
| `nombre` | `String` | ✅ `@NotBlank`, máximo 50 caracteres, solo letras/espacios/apóstrofes/guiones |
| `descripcion` | `String` | ❌ Opcional, máximo 255 caracteres |

```json
{
  "nombre": "Teatro",
  "descripcion": "Categoría de obras de teatro"
}
```

### CategoriaDto

DTO para **modificar** categorías. Sin validaciones (se usan en el servicio).

| Campo | Tipo |
|---|---|
| `nombre` | `String` |
| `descripcion` | `String` |

## 📖 Libro/

### LibroCrearDto

DTO para **crear** libros. Usa la anotación personalizada `@AnioActual`.

| Campo | Tipo | Validaciones |
|---|---|---|
| `isbn` | `String` | ✅ `@NotBlank`, 13 cifras (`\d{13}`) |
| `titulo` | `String` | ✅ `@NotBlank`, mínimo 3 caracteres, solo letras/espacios/apóstrofes/guiones |
| `autor` | `String` | ✅ `@NotBlank`, máximo 50 caracteres, solo letras/espacios/apóstrofes/guiones |
| `anioPublicacion` | `int` | ✅ Mínimo 1000, `@AnioActual` (no superior al año actual) |
| `ejemplares` | `int` | ✅ Mínimo 1 |
| `categoriaId` | `Long` | ✅ `@NotNull` (la categoría debe existir) |

```json
{
  "isbn": "9788491050292",
  "titulo": "Don Quijote de la Mancha",
  "autor": "Miguel de Cervantes",
  "anioPublicacion": 1605,
  "ejemplares": 2,
  "categoriaId": 16
}
```

### LibroDto

DTO para **modificar** libros. Con validaciones similares al de creación.

| Campo | Tipo | Validaciones |
|---|---|---|
| `isbn` | `String` | ✅ 13 cifras |
| `titulo` | `String` | ✅ Mínimo 3 caracteres |
| `autor` | `String` | ✅ Máximo 50 caracteres |
| `anioPublicacion` | `int` | ✅ Mínimo 1000, `@AnioActual` |
| `ejemplares` | `int` | ✅ Mínimo 1 |
| `categoriaId` | `Long` | ✅ |

### LibroRespuestaDto

DTO de **salida** para respuestas de libros. Incluye `id` y `disponibles`.

| Campo | Tipo | Descripción |
|---|---|---|
| `id` | `Long` | Identificador (generado por la BD) |
| `isbn` | `String` | Código ISBN |
| `titulo` | `String` | Título |
| `autor` | `String` | Autor |
| `anioPublicacion` | `Integer` | Año de publicación |
| `ejemplares` | `int` | Total de ejemplares |
| `disponibles` | `int` | Ejemplares disponibles para préstamo |
| `categoriaId` | `Long` | Id de la categoría |

### LibroVencido

DTO especial para listar libros con préstamos vencidos.

| Campo | Tipo | Descripción |
|---|---|---|
| `id` | `Long` | Identificador del libro |
| `titulo` | `String` | Título |
| `autor` | `String` | Autor |
| `diasVencido` | `Long` | Días que lleva vencido el préstamo |

## 📋 Peticiones/

### PeticionCrearDto

DTO para **crear** préstamos (peticiones).

| Campo | Tipo | Validaciones |
|---|---|---|
| `libroId` | `Long` | ✅ `@NotNull` (el libro debe existir) |
| `nombreSocio` | `String` | ✅ `@NotBlank`, entre 2 y 100 caracteres, solo letras/espacios/apóstrofes/guiones |

```json
{
  "libroId": 5,
  "nombreSocio": "Juan Pérez"
}
```

### PeticionDto

DTO de **salida** para respuestas de préstamos. Incluye todas las fechas.

| Campo | Tipo | Descripción |
|---|---|---|
| `id` | `Long` | Identificador de la petición |
| `libroId` | `Long` | Id del libro prestado |
| `tituloLibro` | `String` | Título del libro (para facilitar la lectura) |
| `nombreSocio` | `String` | Nombre del socio |
| `fechaPrestamo` | `LocalDate` | Fecha del préstamo |
| `fechaDevolucionPrevista` | `LocalDate` | Fecha prevista de devolución |
| `fechaDevolucion` | `LocalDate` | Fecha real de devolución (null si no se ha devuelto) |

## 📄 PaginaDto<T>

DTO genérico de **salida** para respuestas paginadas. Convierte un `Page<T>` de Spring Data en un formato más simple para el cliente.

| Campo | Tipo | Descripción |
|---|---|---|
| `contenido` | `List<T>` | Lista de elementos de la página actual |
| `pagina` | `int` | Número de página actual (0-indexed) |
| `tamano` | `int` | Tamaño de la página (número de elementos por página) |
| `totalElementos` | `long` | Total de elementos en todas las páginas |
| `totalPaginas` | `int` | Total de páginas disponibles |

```java
public static <T> PaginaDto<T> desde(Page<T> page) {
    return new PaginaDto<>(
            page.getContent(),
            page.getNumber(),
            page.getSize(),
            page.getTotalElements(),
            page.getTotalPages());
}
```

> Se usa en todos los endpoints que devuelven resultados paginados. El método estático `desde()` convierte automáticamente un `Page<T>` del repositorio en un `PaginaDto<T>` para la respuesta.

## 🏛️ BibliotecaInfoDto

DTO de **salida** en el paquete raíz. Es lo que devuelve `GET /api/biblioteca/info`.

| Campo | Tipo | Descripción |
|---|---|---|
| `nombre` | `String` | Nombre de la biblioteca |
| `maxPrestamos` | `int` | Número máximo de préstamos por socio |
| `diasPrestamo` | `int` | Días que dura un préstamo |

> La validación se hace con **Jakarta Validation** (`@NotBlank`, `@Size`, `@Pattern`, `@Min`, `@NotNull`, etc.) y anotaciones personalizadas (`@AnioActual`). Si los datos no son válidos salta un **400 Bad Request**; si el ISBN o el nombre están repetidos, un **409 Conflict**.

📄 Documentación completa en el [README principal](../../../../../../../README.md)
