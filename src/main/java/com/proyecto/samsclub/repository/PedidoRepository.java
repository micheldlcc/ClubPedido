package com.proyecto.samsclub.repository;

import com.proyecto.samsclub.entity.Pedido;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface PedidoRepository extends JpaRepository<Pedido, Long> {
    // Traer los renglones del historial junto con sus pedidos.
    @EntityGraph(attributePaths = "detalles")
    List<Pedido> findAllByOrderByIdDesc();
}
