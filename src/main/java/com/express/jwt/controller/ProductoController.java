package com.express.jwt.controller;

import com.express.jwt.model.Producto;
import com.express.jwt.service.ProductoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/producto")
@CrossOrigin(origins = "http://localhost:5173")
public class ProductoController {

    @Autowired
    private ProductoService productoService;

    @GetMapping()
    public ResponseEntity<List<Producto>> findAll() {
        List<Producto> productos = productoService.findAll();
        return productos.isEmpty()
                ? ResponseEntity.notFound().build()
                : ResponseEntity.ok(productos);
    }

    @GetMapping("/id/{id}")
    public ResponseEntity<Producto> findById(@PathVariable Long id) {
        Producto producto = productoService.findById(id);
        return producto != null
                ? ResponseEntity.ok(producto)
                : ResponseEntity.notFound().build();
    }

    @PostMapping()
    public ResponseEntity<Producto> save(@RequestBody Producto producto) {
        if (producto == null) {
            return ResponseEntity.badRequest().build();
        }
        Producto savedProducto = productoService.save(producto);
        return ResponseEntity.ok(savedProducto);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Producto> update(@PathVariable Long id,  @RequestBody Producto producto) {
      Producto actualizado = productoService.update(id, producto);
      return actualizado != null
              ? ResponseEntity.ok(actualizado)
              : ResponseEntity.notFound().build();
    }

}