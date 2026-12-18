package com.proyecto.samsclub.dto;

import com.proyecto.samsclub.entity.DetallePedido;
import com.proyecto.samsclub.entity.Pedido;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public record PedidoRespuesta(Long id, LocalDateTime fecha, String estado,
                              BigDecimal totalEstimado, List<Detalle> detalles) {
    public record Detalle(Long productoId, int cantidad, BigDecimal precioUnitario, BigDecimal subtotal) {}

    // Para el recibo basta el identificador del producto y los importes de la compra.
    public static List<Detalle> detallesDe(Pedido pedido) {
        List<Detalle> detalles = new ArrayList<>();
        for (DetallePedido linea : pedido.getDetalles()) {
            Long productoId = linea.getProducto().getId();
            Detalle detalle = new Detalle(productoId, linea.getCantidad(),
                    linea.getPrecioUnitario(), linea.getSubtotal());
            detalles.add(detalle);
        }
        return detalles;
    }

    public static PedidoRespuesta de(Pedido pedido) {
        return new PedidoRespuesta(pedido.getId(), pedido.getFecha(), pedido.getEstado(),
                pedido.getTotalEstimado(), detallesDe(pedido));
    }
}
