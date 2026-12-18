package com.proyecto.samsclub.service;

import com.proyecto.samsclub.dto.*;
import com.proyecto.samsclub.entity.*;
import com.proyecto.samsclub.exception.ReglaNegocioException;
import com.proyecto.samsclub.repository.PedidoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;

@Service
public class PedidoService {
    private static final BigDecimal PRESUPUESTO_MAXIMO = new BigDecimal("999999999999.99");
    private final PedidoRepository pedidos;
    private final ProductoService productos;

    public PedidoService(PedidoRepository pedidos, ProductoService productos) {
        this.pedidos = pedidos;
        this.productos = productos;
    }

    @Transactional(readOnly = true)
    public List<PedidoRespuesta> listar() {
        List<PedidoRespuesta> historial = new ArrayList<>();
        for (Pedido pedido : pedidos.findAllByOrderByIdDesc()) {
            historial.add(PedidoRespuesta.de(pedido));
        }
        return historial;
    }

    @Transactional(readOnly = true)
    public PedidoRespuesta consultar(Long id) {
        return PedidoRespuesta.de(buscarPedido(id));
    }

    // La cotización se calcula en memoria. No guarda un pedido ni descuenta unidades.
    @Transactional(readOnly = true)
    public CotizacionRespuesta cotizar(PedidoSolicitud solicitud, BigDecimal presupuesto) {
        validarPresupuesto(presupuesto);
        Pedido borrador = new Pedido();
        calcularPedido(borrador, solicitud);
        BigDecimal total = borrador.getTotalEstimado();
        BigDecimal saldo = presupuesto.subtract(total);
        return new CotizacionRespuesta(presupuesto, total, saldo, saldo.signum() >= 0,
                PedidoRespuesta.detallesDe(borrador));
    }

    private void validarPresupuesto(BigDecimal presupuesto) {
        if (presupuesto == null || presupuesto.signum() < 0 || presupuesto.scale() > 2
                || presupuesto.compareTo(PRESUPUESTO_MAXIMO) > 0) {
            throw new ReglaNegocioException(400, "PRESUPUESTO_INVALIDO",
                    "Indica un presupuesto de 0 a 999999999999.99 con hasta dos decimales");
        }
    }

    // Solo un pedido a la vez puede reservar las últimas unidades.
    @Transactional
    public PedidoRespuesta crear(PedidoSolicitud solicitud) {
        productos.bloquearInventario();
        Pedido pedido = new Pedido();
        calcularPedido(pedido, solicitud);
        pedido.reservar();
        return PedidoRespuesta.de(pedidos.save(pedido));
    }

    @Transactional
    public PedidoRespuesta modificar(Long id, PedidoSolicitud solicitud) {
        Pedido pedido = bloquearYBuscarPendiente(id);

        // Si la nueva lista falla, la transacción deshace también esta devolución.
        pedido.devolverReserva();
        pedido.vaciar();
        calcularPedido(pedido, solicitud);
        pedido.reservar();
        return PedidoRespuesta.de(pedido);
    }

    @Transactional
    public Map<String, Object> cancelar(Long id) {
        Pedido pedido = bloquearYBuscarPendiente(id);
        pedido.cancelar();
        return Map.of("id", id, "estado", pedido.getEstado(), "mensaje", "Pedido cancelado correctamente");
    }

    // Cotizar, crear y modificar usan las mismas reglas y precios del catálogo.
    private void calcularPedido(Pedido pedido, PedidoSolicitud solicitud) {
        HashSet<Long> idsUsados = new HashSet<>();
        for (PedidoSolicitud.Linea linea : solicitud.productos()) {
            Long id = linea.productoId();
            int cantidad = linea.cantidad();
            // Un conjunto solo acepta cada id una vez.
            if (!idsUsados.add(id)) {
                throw new ReglaNegocioException(400, "PRODUCTO_REPETIDO", "No repitas el producto " + id);
            }

            Producto producto = productos.consultar(id);
            if (cantidad > producto.getExistencia()) {
                throw new ReglaNegocioException(409, "STOCK_INSUFICIENTE",
                        producto.getNombre() + " tiene " + producto.getExistencia()
                                + " unidades disponibles y solicitaste " + cantidad);
            }
            pedido.agregar(producto, cantidad);
        }
    }

    private Pedido buscarPedido(Long id) {
        Pedido pedido = pedidos.findById(id).orElse(null);
        if (pedido == null) {
            throw new ReglaNegocioException(404, "PEDIDO_NO_ENCONTRADO", "No existe el pedido " + id);
        }
        return pedido;
    }

    private Pedido bloquearYBuscarPendiente(Long id) {
        // Modificar y cancelar deben reservar el acceso al inventario antes de leer el pedido.
        productos.bloquearInventario();
        Pedido pedido = buscarPedido(id);
        if (!pedido.estaPendiente()) {
            throw new ReglaNegocioException(409, "PEDIDO_NO_PENDIENTE", "El pedido " + id + " ya está cancelado");
        }
        return pedido;
    }
}
