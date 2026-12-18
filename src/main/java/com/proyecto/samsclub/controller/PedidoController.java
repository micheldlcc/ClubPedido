package com.proyecto.samsclub.controller;

import com.proyecto.samsclub.dto.*;
import com.proyecto.samsclub.service.PedidoService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.net.URI;
import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@RestController
public class PedidoController {
    private final PedidoService service;

    public PedidoController(PedidoService service) {
        this.service = service;
    }

    @PostMapping("/cotizaciones")
    public CotizacionRespuesta cotizar(@RequestParam(required = false) BigDecimal presupuesto,
                                      @Valid @RequestBody PedidoSolicitud solicitud) {
        return service.cotizar(solicitud, presupuesto);
    }

    @GetMapping("/pedidos")
    public List<PedidoRespuesta> listar() {
        return service.listar();
    }

    @GetMapping("/pedidos/{id}")
    public PedidoRespuesta consultar(@PathVariable Long id) {
        return service.consultar(id);
    }

    @PostMapping("/pedidos")
    public ResponseEntity<PedidoRespuesta> crear(@Valid @RequestBody PedidoSolicitud solicitud) {
        PedidoRespuesta pedido = service.crear(solicitud);
        // HTTP 201 indica que se creó el pedido. Location indica dónde consultarlo.
        URI ubicacion = URI.create("/pedidos/" + pedido.id());
        return ResponseEntity.created(ubicacion).body(pedido);
    }

    @PutMapping("/pedidos/{id}")
    public PedidoRespuesta modificar(@PathVariable Long id,
                                     @Valid @RequestBody PedidoSolicitud solicitud) {
        return service.modificar(id, solicitud);
    }

    @DeleteMapping("/pedidos/{id}")
    public Map<String, Object> cancelar(@PathVariable Long id) {
        return service.cancelar(id);
    }
}
