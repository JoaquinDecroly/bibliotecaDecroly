# Biblioteca Decroly

API REST desarrollada con Spring Boot para gestionar los libros, las categorías y los préstamos de una biblioteca.

Permite consultar y administrar el catálogo, comprobar la disponibilidad de los ejemplares, registrar préstamos y controlar las devoluciones.

## Tecnologías

- Java JDK 25
- Spring Boot
- Spring Web MVC
- Spring Data JPA
- MySQL
- Jakarta Validation
- SpringDoc OpenAPI / Swagger
- Maven Wrapper

## Requisitos

- Tener instalado Java JDK 25.
- Tener MySQL instalado y en ejecución.
- Tener creada una base de datos denominada `biblioteca`.
- Tener un cliente HTTP, como Postman, Insomnia o `curl`, para probar la API.

## Configuración

La conexión a MySQL se configura en:

```text
src/main/resources/application.properties
```

Antes de iniciar la aplicación, configura la URL y las credenciales de acceso a la base de datos.

```properties
spring.datasource.url=jdbc:mysql://localhost:3306/biblioteca
spring.datasource.username=TU_USUARIO
spring.datasource.password=TU_CONTRASEÑA
```

Por defecto, el proyecto está configurado para crear o actualizar las tablas con Hibernate:

```properties
spring.jpa.hibernate.ddl-auto=update
```

Además, se pueden configurar el máximo de préstamos por socio y la duración de cada préstamo:

```properties
biblioteca.dias-prestamo=15
biblioteca.max-prestamos=3
```

## Arranque

Desde la carpeta `biblioteca-decroly`, inicia la aplicación con el Maven Wrapper.

### Windows

```bat
.\mvnw.cmd spring-boot:run
```

### Linux / macOS

```bash
./mvnw spring-boot:run
```

También puede iniciarse desde el IDE ejecutando la clase `BibliotecaDecrolyApplication`.

La API estará disponible en:

```text
http://localhost:8080
```

## Documentación de la API

Swagger UI permite consultar y probar los endpoints desde el navegador:

```text
http://localhost:8080/swagger-ui/index.html
```

El documento OpenAPI está disponible en:

```text
http://localhost:8080/v3/api-docs
```

## Recursos principales

| Recurso | Ruta base |
|---|---|
| Libros | `/api/libros` |
| Categorías | `/api/categorias` |
| Préstamos | `/api/prestamos` |
| Información de la biblioteca | `/api/biblioteca` |

La API devuelve las respuestas en formato JSON y utiliza códigos HTTP para indicar el resultado de cada operación. Los errores se devuelven como respuestas `ProblemDetail`.
