package es.decroly.biblioteca.services.categoria;

import es.decroly.biblioteca.domain.Categoria;
import es.decroly.biblioteca.dto.Categoria.CategoriaPeticionDto;

import java.util.List;

public class CategoriaServiceJpa implements CategoriaService{
    @Override
    public List<Categoria> listarCategorias() {
        return List.of();
    }

    @Override
    public Categoria buscarPorId(Long id) {
        return null;
    }

    @Override
    public boolean existePorId(Long id) {
        return false;
    }

    @Override
    public Categoria crear(CategoriaPeticionDto categoria) {
        return null;
    }

    @Override
    public Categoria modificar(Long id, CategoriaPeticionDto categoria) {
        return null;
    }

    @Override
    public void eliminar(Long id) {

    }
}
