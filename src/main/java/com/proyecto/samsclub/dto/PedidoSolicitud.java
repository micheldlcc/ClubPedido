package com.proyecto.samsclub.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.util.List;

public record PedidoSolicitud(
    @NotEmpty(message = "El pedido debe contener productos")
    @Size(max = 15, message = "El pedido admite hasta 15 productos distintos")
    List<@NotNull @Valid Linea> productos
) {
    public record Linea(
        @NotNull(message = "Falta productoId")
        @Positive(message = "productoId debe ser positivo")
        Long productoId,

        @NotNull(message = "Falta cantidad")
        @Positive(message = "La cantidad debe ser un entero mayor que cero")
        Integer cantidad
    ) {}
}
