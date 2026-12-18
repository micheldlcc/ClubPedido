package com.proyecto.samsclub.dto;

import java.math.BigDecimal;
import java.util.List;

// Un saldo negativo indica cuánto falta para cubrir la compra.
public record CotizacionRespuesta(BigDecimal presupuesto, BigDecimal totalEstimado,
                                  BigDecimal saldo, boolean alcanza,
                                  List<PedidoRespuesta.Detalle> detalles) {}
