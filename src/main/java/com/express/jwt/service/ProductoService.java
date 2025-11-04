package com.express.jwt.service;

import com.express.jwt.model.Producto;

import java.util.List;

public interface ProductoService {

    List<Producto> findAll();

    Producto findById(Long id);

    Producto update(Long id, Producto producto);

    Producto save(Producto producto);

    void delete(Long id);

}
