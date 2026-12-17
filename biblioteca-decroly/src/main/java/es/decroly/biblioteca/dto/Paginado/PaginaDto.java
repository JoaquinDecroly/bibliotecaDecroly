package es.decroly.biblioteca.dto.Paginado;

import org.springframework.data.domain.Page;

import java.util.List;

/**
 * Resultado paginado utilizado por la API.
 *
 * @param contenido elementos de la página
 * @param pagina número de página
 * @param tamano tamaño solicitado
 * @param totalElementos número total de elementos
 * @param totalPaginas número total de páginas
 * @param <T> tipo de elemento
 */
public record PaginaDto<T>(List<T> contenido,
                           int pagina,
                           int tamano,
                           long totalElementos,
                           int totalPaginas) {

    public static <T> PaginaDto<T> desde(Page<T> page) {
        return new PaginaDto<>(
                page.getContent(),
                page.getNumber(),
                page.getSize(),
                page.getTotalElements(),
                page.getTotalPages());
    }
}