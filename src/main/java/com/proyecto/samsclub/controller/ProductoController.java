package com.proyecto.samsclub.controller;

import com.proyecto.samsclub.entity.Producto;
import com.proyecto.samsclub.service.ProductoService;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/productos")
public class ProductoController {
    private final ProductoService service;

    public ProductoController(ProductoService service) {
        this.service = service;
    }

    @GetMapping
    public List<Producto> listar(@RequestParam(required = false) Long categoriaId) {
        return service.listar(categoriaId);
    }

    @GetMapping("/{id}")
    public Producto consultar(@PathVariable Long id) {
        return service.consultar(id);
    }
}
