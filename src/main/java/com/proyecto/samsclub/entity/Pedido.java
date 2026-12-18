package com.proyecto.samsclub.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "pedidos")
public class Pedido {
    private static final String PENDIENTE = "pendiente";

    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    // MySQL almacena microsegundos: usamos la misma precisión desde la respuesta inicial.
    @Column(nullable = false)
    private LocalDateTime fecha = LocalDateTime.now(ZoneId.of("America/Mexico_City")).truncatedTo(ChronoUnit.MICROS);
    @Column(nullable = false)
    private String estado = PENDIENTE;
    @Column(nullable = false, precision = 14, scale = 2)
    private BigDecimal totalEstimado = BigDecimal.ZERO;
    @OneToMany(mappedBy = "pedido", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("id ASC")
    private List<DetallePedido> detalles = new ArrayList<>();

    public Long getId() { return id; }
    public LocalDateTime getFecha() { return fecha; }
    public String getEstado() { return estado; }
    public BigDecimal getTotalEstimado() { return totalEstimado; }
    public List<DetallePedido> getDetalles() { return detalles; }

    public void agregar(Producto producto, int cantidad) {
        DetallePedido detalle = new DetallePedido(this, producto, cantidad);
        detalles.add(detalle);
        totalEstimado = totalEstimado.add(detalle.getSubtotal());
    }

    public void reservar() {
        for (DetallePedido detalle : detalles) {
            detalle.getProducto().descontar(detalle.getCantidad());
        }
    }

    public void devolverReserva() {
        for (DetallePedido detalle : detalles) {
            detalle.getProducto().devolver(detalle.getCantidad());
        }
    }

    public void vaciar() {
        detalles.clear();
        totalEstimado = BigDecimal.ZERO;
    }

    public boolean estaPendiente() {
        return PENDIENTE.equals(estado);
    }

    public void cancelar() {
        devolverReserva();
        estado = "cancelado";
    }
}
