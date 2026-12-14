# 🔌 controllers

Reciben las peticiones HTTP y llaman al servicio. **No tienen lógica**: solo conectan la URL con el método del servicio.

```
Petición HTTP → RestController → Service (interfaz) → devuelve JSON
```

| Clase | Ruta base | Servicios que usa |
|---|---|---|
| `LibroRestController` | `/api/libros` | `LibroService` |
| `CategoriaRestController` | `/api/categorias` | `CategoriaService`, `LibroService` |
| `PeticionRestContoller` | `/api/peticiones` | `PeticionService`, `LibroService` |
| `BibliotecaRestController` | `/api/biblioteca` | `BibliotecaService` |

Los servicios se reciben por el **constructor** (inyección de dependencias), que genera Lombok con `@RequiredArgsConstructor` a partir de los atributos `final`: Spring busca la clase con `@Service` que implementa la interfaz (`LibroServiceJpa` / `CategoriaServiceJpa` / `PeticionServiceJpa`) y la pasa.

## 📖 LibroRestController

| Método | Ruta | Método Java | Llama a | Respuestas |
|---|---|---|---|---|
| `GET` | `/api/libros` y `/api/libros?autor=` | `listarLibros(autor)` | `listarLibrosDeAutor(autor)` | 200 |
| `GET` | `/api/libros/disponibles` | `listarLibrosDisponibles()` | `listarLibrosDisponibles()` | 200 |
| `GET` | `/api/libros/{id}` | `getLibroById(id)` | `buscarPorId(id)` | 200 · 404 |
| `POST` | `/api/libros` | `add(dto)` | `crear(dto)` | 201 · 400 · 409 |
| `PUT` | `/api/libros/{id}` | `modProd(id, dto)` | `modificar(id, dto)` | 200 · 400 · 404 · 409 |
| `DELETE` | `/api/libros/{id}` | `remove(id)` | `eliminar(id)` | 204 · 404 |

> El filtro `?autor=` lo resuelve el servicio: si no llega autor devuelve todos los libros.

## 🏷️ CategoriaRestController

| Método | Ruta | Método Java | Llama a | Respuestas |
|---|---|---|---|---|
| `GET` | `/api/categorias` | `listarCategorias()` | `listarCategorias()` | 200 |
| `GET` | `/api/categorias/{id}` | `getCategoriaById(id)` | `buscarPorId(id)` | 200 · 404 |
| `GET` | `/api/categorias/{id}/libros` | `listarLibrosCategoria(id)` | `libroService.obtenerLibrosDeCategoria(id)` | 200 · 404 |
| `POST` | `/api/categorias` | `add(dto)` | `crear(dto)` | 201 · 400 · 409 |
| `PUT` | `/api/categorias/{id}` | `modProd(id, dto)` | `modificar(id, dto)` | 200 · 400 · 404 · 409 |
| `DELETE` | `/api/categorias/{id}` | `remove(id)` | `eliminar(id)` | 204 · 404 |

> En `/{id}/libros` es el **servicio** el que comprueba que la categoría existe: si no existe, lanza un **404**.

## 📋 PeticionRestContoller

| Método | Ruta | Método Java | Llama a | Respuestas |
|---|---|---|---|---|
| `GET` | `/api/peticiones` | `listar(pageable)` | `listar(pageable)` | 200 |
| `GET` | `/api/peticiones/activos` | `listarActivos(pageable)` | `listarActivos(pageable)` | 200 |
| `GET` | `/api/peticiones/vencidos` | `listarVencidos(pageable)` | `listarVencidos(now, pageable)` | 200 |
| `GET` | `/api/peticiones/{id}` | `buscarPorId(id)` | `buscarPorId(id)` | 200 · 404 |
| `POST` | `/api/peticiones` | `crear(dto)` | `crear(datos)` | 201 · 400 · 409 |
| `PUT` | `/api/peticiones/{id}/devolver` | `devolver(id)` | `devolver(id)` | 200 · 404 |
| `GET` | `/api/peticiones/activos/socio?socio=` | `listarActivosPorSocio(socio, pageable)` | `listarActivosPorSocio(socio, pageable)` | 200 |

> Al crear un préstamo, el servicio verifica que el libro tenga ejemplares disponibles y que el socio no exceda el máximo de préstamos configurados.

## 🏛️ BibliotecaRestController

| Método | Ruta | Método Java | Llama a | Respuestas |
|---|---|---|---|---|
| `GET` | `/api/biblioteca/info` | `obtenerInfoBiblioteca()` | `obtenerInfoBiblio()` | 200 |

## 🏷️ Anotaciones

```java
// @RestController  -> Clase que devuelve JSON
// @RequestMapping  -> Ruta base del controller
// @GetMapping / @PostMapping / @PutMapping / @DeleteMapping -> Verbo HTTP
// @RequiredArgsConstructor -> Lombok crea el constructor con los atributos final
// @PathVariable    -> Valor de la ruta -> /libros/{id}
// @RequestParam    -> Valor tras el ?  -> /libros?autor=Ana
// @RequestBody     -> JSON del body a DTO
// @ResponseStatus  -> Código de respuesta: 201 al crear, 204 al borrar
// @Tag             -> Grupo en Swagger
// @Operation       -> Descripción del endpoint en Swagger
// @ApiResponse     -> Respuestas posibles en Swagger
```

## 📄 Paginación

Los endpoints que devuelven listas paginadas usan el parámetro `Pageable` y devuelven un `PaginaDto<T>`:

```
GET /api/libros?page=0&size=10&sort=titulo,asc
```

| Parámetro | Descripción |
|---|---|
| `page` | Número de página (0-indexed) |
| `size` | Tamaño de página (elementos por página) |
| `sort` | Ordenación (campo,dirección) |

El `PaginaDto<T>` contiene:
- `contenido`: lista de elementos de la página
- `pagina`: número de página actual
- `tamano`: tamaño de página
- `totalElementos`: total de elementos
- `totalPaginas`: total de páginas

📄 Documentación completa en el [README principal](../../../../../../../README.md)
