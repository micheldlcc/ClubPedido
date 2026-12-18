package com.proyecto.samsclub.service;

import com.proyecto.samsclub.entity.Producto;
import com.proyecto.samsclub.exception.ReglaNegocioException;
import com.proyecto.samsclub.repository.ProductoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class ProductoService {
    private final ProductoRepository productos;

    public ProductoService(ProductoRepository productos) {
        this.productos = productos;
    }

    public List<Producto> listar(Long categoriaId) {
        if (categoriaId == null) {
            return productos.findAllByOrderByIdAsc();
        }
        if (categoriaId <= 0) {
            throw new ReglaNegocioException(400, "DATOS_INVALIDOS", "categoriaId debe ser positivo");
        }
        return productos.findByCategoria_IdOrderByIdAsc(categoriaId);
    }

    // La consulta individual, la cotización y el pedido usan la misma búsqueda.
    public Producto consultar(Long id) {
        Producto producto = productos.findById(id).orElse(null);
        if (producto == null) {
            throw new ReglaNegocioException(404, "PRODUCTO_NO_ENCONTRADO", "No existe el producto " + id);
        }
        return producto;
    }

    void bloquearInventario() {
        productos.bloquearCatalogo();
    }
}
