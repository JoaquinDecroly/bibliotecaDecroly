# ⚠️ exceptions

Gestión de errores de la API.

```
Service lanza excepción → GlobalErrorHandler la captura → Respuesta JSON con código HTTP
```

| Clase | Qué hace | Código |
|---|---|---|
| `RecursoNoEncontradoException` | Se lanza cuando no existe el recurso (libro, categoría, petición) | **404** |
| `PeticionIncorrectaException` | Se lanza cuando los datos enviados no son válidos | **400** |
| `ConflictoException` | Se lanza cuando se repite un ISBN o un nombre de categoría | **409** |
| `ServicioExternoException` | Se lanza cuando falla un servicio externo | **503** |
| `GlobalErrorHandler` | Captura las excepciones en toda la app y devuelve un `ProblemDetail` | — |

> Las excepciones **no** llevan `@ResponseStatus`: el código HTTP lo decide solo el `GlobalErrorHandler`.

## ¿Cuándo salta cada una?

| Excepción | Ejemplo |
|---|---|
| `RecursoNoEncontradoException` | `GET /api/libros/99` y no existe el libro 99 |
| `PeticionIncorrectaException` | `POST /api/libros` sin título, sin autor, con un ISBN que no tiene 13 cifras, con `ejemplares: 0` o con una categoría que no existe |
| `ConflictoException` | `POST /api/libros` con un ISBN que ya tiene otro libro, o `POST /api/categorias` con un nombre que ya existe |
| `ServicioExternoException` | Fallo al conectar con un servicio externo (API externa, etc.) |

## globalHandler/GlobalErrorHandler

Clase anotada con `@RestControllerAdvice` que intercepta excepciones en todos los controladores REST y las convierte en respuestas HTTP con formato `ProblemDetail` (RFC 7807).

```java
// @RestControllerAdvice -> Se aplica a TODOS los controllers
// @ExceptionHandler(X)  -> Método que se ejecuta cuando salta la excepción X

// RecursoNoEncontradoException   -> 404 + título "Recurso no encontrado"
// PeticionIncorrectaException    -> 400 + título "Peticion incorrecta"
// ConflictoException             -> 409 + título "Conflicto con los datos"
// ServicioExternoException        -> 503 + título "Servicio externo no disponible"
// DataIntegrityViolationException -> 409 + título "Conflicto con los datos" (violación de restricciones BD)
// MethodArgumentNotValidException -> 400 + título "Datos no validos" + lista de errores de validación
```

### Ejemplo de respuesta (recurso no encontrado)

```json
{
  "type": "about:blank",
  "title": "Recurso no encontrado",
  "status": 404,
  "detail": "No se encontró el libro con id: 99",
  "instance": "/api/libros/99"
}
```

### Ejemplo de respuesta (datos no válidos)

```json
{
  "type": "about:blank",
  "title": "Datos no validos",
  "status": 400,
  "detail": "Hay datos no validos en la peticion",
  "errores": {
    "isbn": "El ISBN debe tener 13 cifras",
    "titulo": "El título es obligatorio"
  }
}
```

> El `GlobalErrorHandler` también maneja `MethodArgumentNotValidException` de Jakarta Validation, devolviendo una lista detallada de los campos que fallaron la validación.

📄 Documentación completa en el [README principal](../../../../../../../README.md)
