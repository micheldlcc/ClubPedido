package com.proyecto.samsclub.controller;

import com.proyecto.samsclub.entity.Categoria;
import com.proyecto.samsclub.repository.CategoriaRepository;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
public class CategoriaController {
    private final CategoriaRepository categorias;

    public CategoriaController(CategoriaRepository categorias) {
        this.categorias = categorias;
    }

    @GetMapping("/categorias")
    public List<Categoria> listar() {
        return categorias.findAllByOrderByIdAsc();
    }
}
