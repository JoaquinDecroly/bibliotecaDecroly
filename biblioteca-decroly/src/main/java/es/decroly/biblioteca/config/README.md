# ⚙️ config

Configuración de la aplicación.

| Clase | Qué hace |
|---|---|
| `BibliotecaProperties` | `record` que lee las propiedades con prefijo `biblioteca` de `application.properties` |
| `OpenApiConfig` | Define el título, la versión, la descripción y el contacto que aparecen en Swagger |
| `CorsConfig` | Configura CORS para permitir peticiones desde el frontend |
| `CargaDatosIniciales` | Carga datos de prueba en la base de datos al arrancar la aplicación |

## BibliotecaProperties

```java
@ConfigurationProperties(prefix = "biblioteca")
public record BibliotecaProperties(@DefaultValue("Biblioteca Decroly") String nombre,
                                   @DefaultValue("3") int maxPrestamos,
                                   @DefaultValue("15") int diasPrestamo) { }
```

| Propiedad (`application.properties`) | Campo del record | Para qué sirve | Valor por defecto |
|---|---|---|---|
| `biblioteca.nombre` | `nombre` | Nombre de la biblioteca | Biblioteca Decroly |
| `biblioteca.max-prestamos` | `maxPrestamos` | Número máximo de préstamos por persona | 3 |
| `biblioteca.dias-prestamo` | `diasPrestamo` | Días que dura un préstamo | 15 |

> Spring pasa de `max-prestamos` a `maxPrestamos` automáticamente. Se registra gracias a `@ConfigurationPropertiesScan` en la clase `main`. Si una propiedad no está en el fichero, se usa el valor de `@DefaultValue`.

## OpenApiConfig

```java
@Configuration
@OpenAPIDefinition(info = @Info(title = "Biblioteca Decroly", version = "1.0.0",
        description = "API para gestionar categorías y libros",
        contact = @Contact(name = "...", url = "...")))
```

Swagger UI: `http://localhost:8080/swagger-ui.html`

## CorsConfig

Configura CORS (Cross-Origin Resource Sharing) para permitir peticiones desde el frontend Angular en `http://localhost:4200`.

```java
@Bean
public WebMvcConfigurer corsConfigurer() {
    return new WebMvcConfigurer() {
        @Override
        public void addCorsMappings(CorsRegistry registry) {
            registry.addMapping("/api/**")
                    .allowedOrigins("http://localhost:4200")
                    .allowedMethods("GET", "POST", "PUT", "DELETE", "OPTIONS")
                    .allowedHeaders("*");
        }
    };
}
```

> Permite todos los métodos HTTP (`GET`, `POST`, `PUT`, `DELETE`, `OPTIONS`) desde el origen `http://localhost:4200` para todas las rutas bajo `/api/**`.

## CargaDatosIniciales

Implementa `CommandLineRunner` y se ejecuta al arrancar la aplicación. Carga datos de prueba en la base de datos si está vacía.

```java
@Component
@RequiredArgsConstructor
public class CargaDatosIniciales implements CommandLineRunner {
    private final CategoriaRepository categoriaRepository;
    private final LibroRepository libroRepository;
    private final PeticionRepository peticionRepository;
    private final BibliotecaProperties bibliotecaProperties;
}
```

**Datos que carga:**
- 3 categorías (Novela, Historia, Tecnología)
- 6 libros (2 por categoría)
- 3 préstamos de ejemplo:
  - 1 activo y vencido
  - 1 ya devuelto
  - 1 activo

> Solo carga los datos si la base de datos está vacía (comprueba `count() > 0` en cada repositorio).

📄 Documentación completa en el [README principal](../../../../../../../README.md)
