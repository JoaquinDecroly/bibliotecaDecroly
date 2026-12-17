package es.decroly.biblioteca.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.data.web.PageableHandlerMethodArgumentResolver;
import org.springframework.web.method.support.HandlerMethodArgumentResolver;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.util.List;

/**
 * Configuración web adicional de la aplicación.
 *
 * <p>Registra el resolvedor de parámetros de paginación de Spring MVC y permite
 * convertir automáticamente parámetros como {@code pagina} y {@code tamano} en
 * objetos {@link org.springframework.data.domain.Pageable}.</p>
 *
 * @author Equipo de desarrollo de Biblioteca Decroly
 * @version 1.0
 */
@Configuration
public class WebConfig implements WebMvcConfigurer {

    @Override
    public void addArgumentResolvers(List<HandlerMethodArgumentResolver> resolvers) {
        PageableHandlerMethodArgumentResolver resolver = new PageableHandlerMethodArgumentResolver();
        resolvers.add(resolver);
    }
}
