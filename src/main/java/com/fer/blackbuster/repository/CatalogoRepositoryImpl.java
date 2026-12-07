package com.fer.blackbuster.repository;

import com.fer.blackbuster.dao.CatalogoDAO;
import com.fer.blackbuster.dao.PersistenciaException;
import com.fer.blackbuster.model.Catalogo;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

public class CatalogoRepositoryImpl implements CatalogoRepository {

    private final CatalogoDAO catalogoDAO;

    public CatalogoRepositoryImpl(CatalogoDAO catalogoDAO) {
        this.catalogoDAO = Objects.requireNonNull(catalogoDAO, "El CatalogoDAO no puede ser nulo.");
    }

    @Override
    public List<Catalogo> obtenerTodos() throws PersistenciaException {
        return catalogoDAO.obtenerTodos();
    }

    @Override
    public Optional<Catalogo> buscarPorId(int id) throws PersistenciaException {
        if (id <= 0) {
            return Optional.empty();
        }
        return catalogoDAO.obtenerTodos().stream()
                .filter(item -> item.getId() == id)
                .findFirst();
    }

    @Override
    public void guardar(Catalogo item) throws PersistenciaException {
        if (item == null) {
            throw new IllegalArgumentException("El ítem del catálogo no puede ser nulo.");
        }
        catalogoDAO.insertar(item);
    }

    @Override
    public void actualizar(Catalogo item) throws PersistenciaException {
        if (item == null) {
            throw new IllegalArgumentException("El ítem del catálogo no puede ser nulo.");
        }
        catalogoDAO.actualizar(item);
    }

    @Override
    public void eliminar(int id) throws PersistenciaException {
        catalogoDAO.eliminar(id);
    }
}