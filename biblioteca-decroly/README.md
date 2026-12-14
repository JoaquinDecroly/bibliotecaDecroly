# 📚 Biblioteca Decroly · API REST

API REST hecha con **Spring Boot** y **Spring Data JPA** para gestionar los **libros**, **categorías** y **préstamos** de una biblioteca.
Los datos se persisten en **base de datos** y la API está documentada con **Swagger (OpenAPI)**.

---

## 🧭 Flujo de la aplicación

```mermaid
flowchart LR
   A["Cliente / Swagger"] -->|"Petición HTTP"| B["RestController"]
   B -->|"Llama a"| C["Service (interfaz)"]
   C -->|"Implementado en"| D["ServiceJPA (lógica)"]
   D -->|"Usa"| E["JpaRepository"]
   E -->|"Accede a"| F["Base de Datos"]
   D -. "Error" .-> G["GlobalErrorHandler"]
   G -. "400 / 404 / 409 / 503 en JSON" .-> A
```

1. **El cliente** hace una petición HTTP (GET, POST, PUT, DELETE).
2. **El `RestController`** recibe la petición, valida los DTOs y llama al método del servicio.
3. **El `Service` (interfaz)** declara qué métodos existen: listar, buscar, crear, modificar y eliminar.
4. **El `ServiceJPA`** desarrolla esos métodos usando los repositorios JPA para acceder a la base de datos.
5. **Los `JpaRepository`** proporcionan métodos CRUD automáticos y consultas personalizadas.
6. **Si algo falla**, el servicio lanza una excepción (`RecursoNoEncontradoException`, `PeticionIncorrectaException`, `ConflictoException`) y el **`GlobalErrorHandler`** la convierte en una respuesta JSON con su código HTTP.

> Los endpoints paginados devuelven `Page<T>` del repositorio, que se convierten a `PaginaDto<T>` en el controller para un formato más simple al cliente.

---

## 🗂️ Estructura del proyecto

```
biblioteca-decroly/
├── pom.xml
└── src/
    ├── main/
    │   ├── java/es/decroly/biblioteca/
    │   │   ├── BibliotecaDecrolyApplication.java  → Arranque de la app
    │   │   ├── anotations/   → Anotaciones personalizadas de validación
    │   │   ├── config/       → Configuración (Swagger, CORS, carga de datos)
    │   │   ├── controllers/  → Endpoints REST
    │   │   ├── domain/       → Entidades JPA (Libro, Categoria, Peticion)
    │   │   ├── dto/          → DTOs de entrada/salida y PaginaDto
    │   │   ├── exceptions/   → Excepciones y GlobalErrorHandler
    │   │   ├── repositories/ → Repositorios JPA
    │   │   └── services/     → Lógica de negocio (interfaces + implementaciones JPA)
    │   └── resources/
    │       └── application.properties
    └── test/
        └── java/es/decroly/biblioteca/  → Tests
├── docs/      → openapi.json (exportado de /v3/api-docs)
└── postman/   → Colección de Postman exportada (.json)
```

Cada carpeta tiene su propio `README.md` con el detalle de sus clases.

---

## 🧩 Clases principales

| Clase | Función |
|---|---|
| `BibliotecaDecrolyApplication` | Clase `main` que arranca Spring Boot |
| `BibliotecaProperties` | Lee las propiedades `biblioteca.*` de `application.properties` |
| `OpenApiConfig` | Configuración de Swagger (OpenAPI) |
| `CorsConfig` | Configura CORS para el frontend |
| `CargaDatosIniciales` | Carga datos de prueba al arrancar si la BD está vacía |
| `LibroRestController` / `CategoriaRestController` / `PeticionRestContoller` / `BibliotecaRestController` | Exponen los endpoints REST |
| `Libro` / `Categoria` / `Peticion` | Entidades JPA del dominio |
| `LibroCrearDto` / `LibroDto` / `LibroRespuestaDto` / `LibroVencido` | DTOs de libros |
| `CategoriaCrearDto` / `CategoriaDto` | DTOs de categorías |
| `PeticionCrearDto` / `PeticionDto` | DTOs de préstamos |
| `PaginaDto<T>` | DTO genérico para respuestas paginadas |
| `BibliotecaInfoDto` | Datos que devuelve `/api/biblioteca/info` |
| `LibroService` / `CategoriaService` / `PeticionService` / `BibliotecaService` | Interfaces con los métodos del servicio |
| `LibroServiceJpa` / `CategoriaServiceJpa` / `PeticionServiceJpa` / `BibliotecaServiceBase` | Implementaciones JPA de los servicios |
| `LibroRepository` / `CategoriaRepository` / `PeticionRepository` | Repositorios JPA (acceso a BD) |
| `@AnioActual` / `@FechaDevolucionPrevista` | Anotaciones personalizadas de validación |
| `RecursoNoEncontradoException` | Se lanza cuando no existe el recurso → **404** |
| `PeticionIncorrectaException` | Se lanza cuando los datos no son válidos → **400** |
| `ConflictoException` | Se lanza cuando hay conflicto de datos → **409** |
| `ServicioExternoException` | Se lanza cuando falla un servicio externo → **503** |
| `GlobalErrorHandler` | Captura las excepciones y devuelve el error en JSON (ProblemDetail) |

---

## 🔌 Endpoints

### 📖 Libros (`/api/libros`)

| Método | Ruta | Descripción | Respuestas |
|---|---|---|---|
| `GET` | `/api/libros` | Lista todos los libros (paginado) | 200 |
| `GET` | `/api/libros?autor=` | Filtra por autor (paginado) | 200 |
| `GET` | `/api/libros?texto=` | Busca por texto en título o autor (paginado) | 200 |
| `GET` | `/api/libros/disponibles` | Lista los libros con ejemplares disponibles (paginado) | 200 |
| `GET` | `/api/libros/{id}` | Obtiene un libro por id | 200 · 404 |
| `POST` | `/api/libros` | Crea un libro | 201 · 400 · 409 |
| `PUT` | `/api/libros/{id}` | Modifica un libro por id | 200 · 400 · 404 · 409 |
| `DELETE` | `/api/libros/{id}` | Elimina un libro por id | 204 · 404 |

### 🏷️ Categorías (`/api/categorias`)

| Método | Ruta | Descripción | Respuestas |
|---|---|---|---|
| `GET` | `/api/categorias` | Lista todas las categorías | 200 |
| `GET` | `/api/categorias?texto=` | Busca por nombre o descripción (paginado) | 200 |
| `GET` | `/api/categorias/{id}` | Obtiene una categoría por id | 200 · 404 |
| `GET` | `/api/categorias/{id}/libros` | Lista los libros de una categoría (paginado) | 200 · 404 |
| `POST` | `/api/categorias` | Crea una categoría | 201 · 400 · 409 |
| `PUT` | `/api/categorias/{id}` | Modifica una categoría por id | 200 · 400 · 404 · 409 |
| `DELETE` | `/api/categorias/{id}` | Elimina una categoría por id | 204 · 404 |

### 📋 Préstamos (`/api/peticiones`)

| Método | Ruta | Descripción | Respuestas |
|---|---|---|---|
| `GET` | `/api/peticiones` | Lista todos los préstamos (paginado) | 200 |
| `GET` | `/api/peticiones/activos` | Lista préstamos activos (sin devolver, paginado) | 200 |
| `GET` | `/api/peticiones/vencidos` | Lista préstamos vencidos (paginado) | 200 |
| `GET` | `/api/peticiones/{id}` | Obtiene un préstamo por id | 200 · 404 |
| `POST` | `/api/peticiones` | Crea un nuevo préstamo | 201 · 400 · 409 |
| `PUT` | `/api/peticiones/{id}/devolver` | Registra la devolución de un préstamo | 200 · 404 |
| `GET` | `/api/peticiones/activos/socio?socio=` | Lista libros activos de un socio (paginado) | 200 |

### 🏛️ Biblioteca (`/api/biblioteca`)

| Método | Ruta | Descripción | Respuestas |
|---|---|---|---|
| `GET` | `/api/biblioteca/info` | Nombre de la biblioteca, máximo de préstamos y días de préstamo configurados | 200 |

### 📏 Reglas

| Recurso | Reglas |
|---|---|
| Categoría | `nombre` obligatorio, máximo 50 caracteres y no se repite (sin distinguir mayúsculas) |
| Libro | `isbn` de 13 cifras y no se repite · `titulo` y `autor` obligatorios · `ejemplares` ≥ 1 · `categoriaId` debe existir |
| Libro | Al crear, `disponibles` = `ejemplares`. Al modificar los ejemplares, los disponibles se actualizan |

### 📨 Ejemplos de body

```json
// POST /api/libros
{
  "isbn": "9788491050292",
  "titulo": "Don Quijote de la Mancha",
  "autor": "Miguel de Cervantes",
  "anioPublicacion": 1605,
  "ejemplares": 2,
  "categoriaId": 16
}
```

```json
// POST /api/categorias
{
  "nombre": "Teatro",
  "descripcion": "Categoría de obras de teatro"
}
```

### ⚠️ Respuestas de error

| Código | Cuándo |
|---|---|
| `400 Bad Request` | Faltan datos obligatorios, validaciones fallan (ISBN sin 13 cifras, nombre > 50 caracteres, `ejemplares < 1`), o el libro no tiene ejemplares disponibles |
| `404 Not Found` | No existe el libro, categoría o préstamo con ese id |
| `409 Conflict` | El ISBN o el nombre de la categoría ya existe, o violación de integridad de datos |
| `503 Service Unavailable` | Fallo en un servicio externo |

Los errores salen en formato `ProblemDetail`:

```json
{
  "type": "about:blank",
  "title": "Recurso no encontrado",
  "status": 404,
  "detail": "No se encontró el libro con id: 99",
  "instance": "/api/libros/99"
}
```

---

## ⚙️ Configuración

`src/main/resources/application.properties`:

```properties
spring.application.name=biblioteca-decroly
biblioteca.nombre=Biblioteca Decroly
biblioteca.max-prestamos=3
biblioteca.dias-prestamo=15
server.port=8080
spring.mvc.problemdetails.enabled=true
```

| Propiedad | Para qué sirve | Valor por defecto |
|---|---|---|
| `spring.application.name` | Nombre de la aplicación en Spring | — |
| `biblioteca.nombre` | Nombre de la biblioteca que devuelve `/api/biblioteca/info` | `Biblioteca Decroly` |
| `biblioteca.max-prestamos` | Número máximo de préstamos que puede tener una persona a la vez | `3` |
| `biblioteca.dias-prestamo` | Días que dura un préstamo | `15` |
| `server.port` | Puerto en el que arranca la aplicación | `8080` |
| `spring.mvc.problemdetails.enabled` | Hace que los errores del propio Spring (JSON mal formado, id que no es un número…) también salgan como `ProblemDetail` | `false` |

Spring carga las propiedades `biblioteca.*` en el record `BibliotecaProperties` (gracias a `@ConfigurationPropertiesScan`). Si alguna no está en el fichero, se usa el valor por defecto indicado con `@DefaultValue` en el propio record. El endpoint `GET /api/biblioteca/info` devuelve los valores cargados:

```json
{
  "nombre": "Biblioteca Decroly",
  "maxPrestamos": 3,
  "diasPrestamo": 15
}
```

---

## 🏷️ Anotaciones usadas

```java
// ---- Spring Web ----
// @RestController      -> Clase que devuelve JSON
// @RequestMapping      -> Ruta base del controller
// @GetMapping          -> LEER datos
// @PostMapping         -> CREAR recurso
// @PutMapping          -> MODIFICAR recurso
// @DeleteMapping       -> BORRAR recurso
// @PathVariable        -> Valor de la ruta  -> /libros/{id}
// @RequestParam        -> Valor tras el ?   -> /libros?autor=Ana
// @ResponseStatus      -> Fija el código HTTP de respuesta (201, 204)
// @RequestBody         -> JSON del body a objeto Java

// ---- Spring Data JPA ----
// @Entity              -> Marca una clase como entidad JPA
// @Table              -> Nombre de la tabla en la BD
// @Id                 -> Campo identificador primario
// @GeneratedValue      -> La BD genera el ID automáticamente
// @Column             -> Configuración de columna
// @ManyToOne          -> Relación muchos a uno
// @JoinColumn         -> Columna de unión para relaciones
// @Repository         -> Marca un repositorio JPA

// ---- Spring ----
// @Service             -> Spring crea el servicio y lo inyecta en los controllers
// @Configuration       -> Clase de configuración
// @ConfigurationProperties -> Lee propiedades con un prefijo
// @RestControllerAdvice    -> Manejador global de errores
// @ExceptionHandler        -> Qué hacer con cada excepción
// @Transactional       -> Asegura ejecución en transacción

// ---- Swagger ----
// @Tag / @Operation / @ApiResponse / @OpenAPIDefinition -> Documentación
// @Schema             -> Descripción y ejemplo de cada campo

// ---- Jakarta Validation ----
// @NotBlank / @NotNull -> Validaciones de campos obligatorios
// @Size / @Min / @Max  -> Validaciones de rango
// @Pattern             -> Validación con regex
// @Valid               -> Activa validación en cascada

// ---- Lombok ----
// @Getter / @Setter / @NoArgsConstructor / @AllArgsConstructor -> Genera código repetitivo
// @RequiredArgsConstructor -> Constructor con los atributos final (inyección por constructor)
```

---

## ▶️ Cómo ejecutarlo

```bash
git clone https://github.com/JoaquinDecroly/bibliotecaDecroly.git
cd bibliotecaDecroly/biblioteca-decroly
./mvnw spring-boot:run
```

En Windows: `mvnw.cmd spring-boot:run`

Una vez arrancada la aplicación, la documentación interactiva de Swagger está en:

```
http://localhost:8080/swagger-ui.html
```

El JSON de OpenAPI está en `http://localhost:8080/v3/api-docs` y exportado en `docs/openapi.json`.

### 🧪 Tests

```bash
./mvnw test
```

### 📮 Postman

La colección exportada está en `postman/Biblioteca Decroly.postman_collection.json`. Con la aplicación arrancada, impórtala en Postman y ejecútala entera con el **Runner**.

- Usa la variable `baseUrl` (`http://localhost:8080`).
- Cada petición comprueba su código de estado e incluye los casos de error (400, 404 y 409).
- Guarda en variables el id de la categoría y del libro creados (`categoriaId`, `libroId`) y los usa en las peticiones siguientes.
- Al final borra lo que ha creado, así que se puede repetir sin reiniciar la aplicación.

---

## 🛠️ Tecnologías

- **Java 25**
- **Spring Boot 4.1.1** (Spring Web MVC, Spring Data JPA)
- **SpringDoc OpenAPI 3.1.0** (Swagger UI)
- **H2 Database** (base de datos en memoria para desarrollo)
- **Jakarta Validation** (validación de DTOs)
- **Jackson 3** (lectura de JSON)
- **Lombok**
- **JUnit 5**
- **Maven**

---

👤 **Autor:** Joaquín Valentín Ottonello · [@JoaquinDecroly](https://github.com/JoaquinDecroly)
