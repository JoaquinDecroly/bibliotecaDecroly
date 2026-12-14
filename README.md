# Biblioteca Decroly

API REST desarrollada con Spring Boot para gestionar el catálogo y los préstamos de una biblioteca. Permite administrar libros y categorías, consultar disponibilidad y registrar préstamos y devoluciones.

La aplicación está construida con **Java 25**, **Spring Data JPA** y **MySQL**. Incluye validación de datos y documentación interactiva de la API con **OpenAPI/Swagger**.

## Requisitos

- JDK 25.
- MySQL en ejecución, con una base de datos llamada `biblioteca`.
- Maven (opcional): el proyecto incluye Maven Wrapper.

La conexión a MySQL se configura en `src/main/resources/application.properties`. Ajusta allí la URL, el usuario y la contraseña según tu entorno. Al iniciar, la aplicación crea las tablas mediante JPA y carga datos de ejemplo si la base de datos está vacía.

## Ejecutar

Desde la carpeta `biblioteca-decroly`:

**Windows**

```bat
.\mvnw.cmd spring-boot:run
```

**Linux / macOS**

```bash
./mvnw spring-boot:run
```

La API queda disponible en `http://localhost:8080`.

## Documentación

Con la aplicación en ejecución, la documentación interactiva está en [Swagger UI](http://localhost:8080/swagger-ui/index.html) y el documento OpenAPI en `http://localhost:8080/v3/api-docs`.

Los recursos principales son:

- `/api/libros`: gestión y búsqueda de libros.
- `/api/categorias`: gestión y búsqueda de categorías.
- `/api/prestamos`: registro y consulta de préstamos y devoluciones.
- `/api/biblioteca/info`: información general y configuración de la biblioteca.

## Pruebas

```bash
./mvnw test
```
