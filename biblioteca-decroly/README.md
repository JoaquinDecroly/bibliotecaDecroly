# 📚 Biblioteca Decroly · API REST

API REST hecha con **Spring Boot** y **Spring Data JPA** para gestionar los **libros**, **categorías** y **préstamos** de una biblioteca.
Los datos se persisten en **MySQL** y la API está documentada con **Swagger (OpenAPI)**.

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

### 📋 Préstamos (`/api/prestamos`)

| Método | Ruta | Descripción | Respuestas |
|---|---|---|---|
| `GET` | `/api/prestamos` | Lista todos los préstamos (paginado) | 200 |
| `GET` | `/api/prestamos?activos=true` | Lista préstamos activos (sin devolver, paginado) | 200 |
| `GET` | `/api/prestamos?socio=` | Lista libros activos de un socio (paginado) - RETO | 200 |
| `GET` | `/api/prestamos/vencidos` | Lista préstamos vencidos (paginado) | 200 |
| `POST` | `/api/prestamos` | Crea un nuevo préstamo | 201 · 400 · 404 · 409 |
| `PUT` | `/api/prestamos/{id}/devolucion` | Registra la devolución de un préstamo | 200 · 404 · 409 |

### 🏛️ Biblioteca (`/api/biblioteca`)

| Método | Ruta | Descripción | Respuestas |
|---|---|---|---|
| `GET` | `/api/biblioteca/info` | Nombre de la biblioteca, máximo de préstamos y días de préstamo configurados | 200 |

### 📏 Reglas

| Recurso | Reglas |
|---|---|
| Categoría | `nombre` obligatorio, máximo 50 caracteres y no se repite (sin distinguir mayúsculas) · No se puede borrar si tiene libros |
| Libro | `isbn` de 13 cifras y no se repite · `titulo` y `autor` obligatorios · `ejemplares` ≥ 1 · `categoriaId` debe existir · No se puede borrar si tiene préstamos activos |
| Libro | Al crear, `disponibles` = `ejemplares`. Al modificar, no se pueden reducir ejemplares por debajo de los préstamos activos |
| Préstamo | `libroId` debe existir · `nombreSocio` obligatorio (máximo 100 caracteres) · No se puede prestar si no hay ejemplares disponibles · Un socio no puede tener más de `biblioteca.max-prestamos` préstamos activos |
| Préstamo | Al prestar, `disponibles` del libro baja en 1 · Al devolver, `disponibles` sube en 1 · No se puede devolver un préstamo ya devuelto |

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

```json
// POST /api/prestamos
{
  "libroId": 1,
  "nombreSocio": "Lucía Pérez"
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

### Base de datos

Antes de arrancar la aplicación, crea la base de datos y el usuario con el script:

```bash
mysql -u root -p < docs/sql/crear-bd.sql
```

El script `docs/sql/crear-bd.sql` crea:
- La base de datos `biblioteca`
- El usuario `biblioteca` con contraseña `biblioteca`
- Permisos para ese usuario solo sobre la base de datos `biblioteca`

`src/main/resources/application.properties`:

```properties
# CONEXIÓN A MYSQL
spring.datasource.url=jdbc:mysql://localhost:3306/biblioteca
spring.datasource.username=biblioteca
spring.datasource.password=biblioteca
spring.datasource.driver-class-name=com.mysql.cj.jdbc.Driver

# CONFIGURACIÓN JPA / HIBERNATE
spring.jpa.hibernate.ddl-auto=update
spring.jpa.show-sql=true
spring.jpa.properties.hibernate.format_sql=true

# CONFIGURACIÓN DEL PRÉSTAMO
biblioteca.dias-prestamo=15
biblioteca.max-prestamos=3

# CONFIGURACIÓN GENERAL
server.port=8080
spring.mvc.problemdetails.enabled=true
```

| Propiedad | Para qué sirve | Valor por defecto |
|---|---|---|
| `spring.datasource.url` | URL de conexión a MySQL | `jdbc:mysql://localhost:3306/biblioteca` |
| `spring.datasource.username` | Usuario de la base de datos | `biblioteca` |
| `spring.datasource.password` | Contraseña del usuario | `biblioteca` |
| `spring.jpa.hibernate.ddl-auto` | Crea/actualiza las tablas automáticamente | `update` |
| `spring.jpa.show-sql` | Muestra las consultas SQL en el log | `true` |
| `biblioteca.dias-prestamo` | Días que dura un préstamo | `15` |
| `biblioteca.max-prestamos` | Número máximo de préstamos por socio | `3` |
| `server.port` | Puerto en el que arranca la aplicación | `8080` |
| `spring.mvc.problemdetails.enabled` | Errores de Spring en formato ProblemDetail | `true` |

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

### 1. Crear la base de datos

```bash
mysql -u root -p < docs/sql/crear-bd.sql
```

### 2. Arrancar la aplicación

```bash
git clone https://github.com/JoaquinDecroly/bibliotecaDecroly.git
cd bibliotecaDecroly/biblioteca-decroly
./mvnw spring-boot:run
```

En Windows: `mvnw.cmd spring-boot:run`

Al arrancar por primera vez, la aplicación:
- Crea las tablas con Hibernate (`ddl-auto=update`)
- Carga datos de ejemplo (3 categorías, 6 libros, 3 préstamos) si la base de datos está vacía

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
- **MySQL** (base de datos persistente)
- **Jakarta Validation** (validación de DTOs)
- **Jackson 3** (lectura de JSON)
- **Lombok**
- **JUnit 5**
- **Maven**

---

## 📝 Cambios de la Fase 2

### De memoria a base de datos
- Los datos que antes estaban en listas en memoria ahora se persisten en MySQL
- Se crearon las entidades JPA `@Entity` para `Categoria`, `Libro` y `Peticion`
- Se añadieron repositorios JPA que extienden `JpaRepository`
- La aplicación se conecta con un usuario propio de MySQL (`biblioteca`), no con `root`

### Relaciones entre entidades
- `Libro` tiene una relación `@ManyToOne` con `Categoria` (antes `categoriaId` era un Long)
- `Peticion` tiene una relación `@ManyToOne` con `Libro`
- Las columnas de unión se llaman `categoria_id` y `libro_id`

### DTOs de respuesta
- Las respuestas de la API no devuelven las entidades directamente para no exponer la estructura de la BD
- Se creó `LibroRespuestaDto` que devuelve `categoriaId` en lugar de la entidad `Categoria` completa
- Los controladores convierten las entidades a DTOs antes de responder

### Validación con Bean Validation
- Las validaciones de formato pasaron del servicio a los DTOs de petición
- `@NotBlank`, `@Size`, `@Pattern` (ISBN de 13 cifras), `@Min`, `@NotNull` en los DTOs
- El `GlobalErrorHandler` captura `MethodArgumentNotValidException` y devuelve 400 con un mapa `errores` campo → mensaje
- Las reglas que necesitan la base de datos (ISBN repetido, categoría que no existe, etc.) siguen en el servicio

### Consultas y paginación
- `GET /api/libros` ahora es paginado con `Pageable` y parámetros `?page=0&size=10&sort=titulo`
- Filtros: `?texto=` (título o autor), `?categoriaId=`, `?autor=`
- Consultas por nombre de método: `findByAutorContainingIgnoreCase`, `existsByIsbn`, `countByNombreSocioIgnoreCaseAndFechaDevolucionIsNull`
- Consultas con `@Query` en JPQL: búsqueda de texto en título/autor, préstamos vencidos
- Se añadió `@EnableSpringDataWebSupport(pageSerializationMode = VIA_DTO)` para serializar las páginas correctamente

### Préstamos y devoluciones
- Nuevos endpoints: `POST /api/prestamos` y `PUT /api/prestamos/{id}/devolucion`
- Los métodos de préstamo y devolución son `@Transactional` porque modifican dos tablas (libro y préstamo)
- Reglas de negocio: comprobar ejemplares disponibles, límite de préstamos por socio, préstamos activos de un libro
- Endpoint RETO: `GET /api/prestamos/socio?socio=` para listar libros activos de un socio

### Borrados protegidos
- No se puede borrar una categoría que tiene libros (409)
- No se puede borrar un libro que tiene préstamos activos (409)
- Se añadió handler para `DataIntegrityViolationException` como red de seguridad

### Datos de ejemplo
- `CargaDatosIniciales` comprueba si la BD está vacía antes de cargar datos
- Carga 3 categorías, 6 libros y 3 préstamos (uno vencido, uno devuelto, uno activo)

---

👤 **Autor:** Joaquín Valentín Ottonello · [@JoaquinDecroly](https://github.com/JoaquinDecroly)
