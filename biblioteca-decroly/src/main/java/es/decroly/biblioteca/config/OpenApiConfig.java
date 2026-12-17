package es.decroly.biblioteca.config;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.info.Contact;
import io.swagger.v3.oas.annotations.info.Info;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.web.config.EnableSpringDataWebSupport;
import static org.springframework.data.web.config.EnableSpringDataWebSupport.PageSerializationMode.VIA_DTO;

/**
 * Configuración de la documentación OpenAPI de la API.
 *
 * <p>Define los metadatos generales publicados en Swagger y configura la
 * paginación de Spring Data para representar las respuestas mediante DTOs. La
 * documentación facilita la exploración y prueba de los endpoints REST.</p>
 *
 * @author Equipo de desarrollo de Biblioteca Decroly
 * @version 1.0
 */
@Configuration
@OpenAPIDefinition(info = @Info(
        title = "Biblioteca Decroly",
        version = "1.0.0",
        description = "API para gestionar categorías y libros",
        contact = @Contact(
                name = "Joaquín Valentín Ottonello",
                url = "https://github.com/JoaquinDecroly")))
@EnableSpringDataWebSupport(pageSerializationMode = VIA_DTO)
public class OpenApiConfig {

}
