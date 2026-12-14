# 🧱 domain

Entidades JPA de la aplicación: los objetos que se mapean a tablas de la base de datos.

## 📖 Libro

| Campo | Tipo | Descripción |
|---|---|---|
| `id` | `Long` | Identificador (generado por la BD) |
| `isbn` | `String` | Código ISBN (13 cifras, único) |
| `titulo` | `String` | Título |
| `autor` | `String` | Autor |
| `anioPublicacion` | `Integer` | Año de publicación |
| `ejemplares` | `int` | Número total de ejemplares |
| `disponibles` | `int` | Ejemplares disponibles para préstamo |
| `categoria` | `Categoria` | Categoría a la que pertenece (relación ManyToOne) |

## 🏷️ Categoria

| Campo | Tipo | Descripción |
|---|---|---|
| `id` | `Long` | Identificador (generado por la BD) |
| `nombre` | `String` | Nombre de la categoría (único, máximo 50 caracteres) |
| `descripcion` | `String` | Descripción |

## 📋 Peticion

Representa un préstamo de libro a un socio.

| Campo | Tipo | Descripción |
|---|---|---|
| `id` | `Long` | Identificador (generado por la BD) |
| `libro` | `Libro` | Libro prestado (relación ManyToOne) |
| `nombreSocio` | `String` | Nombre del socio (máximo 100 caracteres) |
| `fechaPrestamo` | `LocalDate` | Fecha del préstamo |
| `fechaDevolucionPrevista` | `LocalDate` | Fecha prevista de devolución |
| `fechaDevolucion` | `LocalDate` | Fecha real de devolución (null si no se ha devuelto) |

## 🔗 Relaciones

```
Categoria (1) ──── (N) Libro      → a través de Libro.categoria
Libro (1) ──────── (N) Peticion   → a través de Peticion.libro
```

## 🏷️ Anotaciones JPA usadas

```java
// @Entity              -> Marca la clase como entidad JPA
// @Table              -> Nombre de la tabla en la BD
// @Id                 -> Marca el campo como identificador primario
// @GeneratedValue      -> Indica que la BD genera el ID automáticamente
// @Column             -> Configuración de la columna (nullable, length, etc.)
// @ManyToOne          -> Relación muchos a uno
// @JoinColumn         -> Columna de unión para la relación
```

## 🏷️ Anotaciones Lombok

```java
// @Getter             -> Genera los getters
// @Setter             -> Genera los setters
// @NoArgsConstructor  -> Constructor vacío (lo necesita JPA)
// @AllArgsConstructor -> Constructor con todos los campos
// @Schema (Swagger)   -> Descripción y ejemplo de cada campo en la documentación
```

> La tabla de `Peticion` se llama `prestamos` en la base de datos (anotación `@Table(name = "prestamos")`).

📄 Documentación completa en el [README principal](../../../../../../../README.md)
