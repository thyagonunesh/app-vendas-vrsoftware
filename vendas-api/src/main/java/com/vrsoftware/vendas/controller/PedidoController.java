package com.vrsoftware.vendas.controller;

import com.vrsoftware.vendas.dto.Pedido;
import com.vrsoftware.vendas.message.PedidoProducer;
import com.vrsoftware.vendas.service.PedidoStatusService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.time.LocalDateTime;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/pedidos")
public class PedidoController {

    private final PedidoProducer producer;
    private final PedidoStatusService statusService;

    public PedidoController(PedidoProducer producer, PedidoStatusService statusService) {
        this.producer = producer;
        this.statusService = statusService;
    }

    @PostMapping
    public ResponseEntity<?> novoPedido(@Valid @RequestBody Pedido pedido) {
        if (pedido.getId() == null) pedido.setId(UUID.randomUUID());
        if (pedido.getDataCriacao() == null) pedido.setDataCriacao(LocalDateTime.now());
        // publica
        statusService.set(pedido.getId(), "RECEBIDO");
        producer.publicarPedido(pedido);
        return ResponseEntity.accepted()
                .location(URI.create("/api/pedidos/status/" + pedido.getId()))
                .body(Map.of("id", pedido.getId()));
    }

    @GetMapping("/status/{id}")
    public ResponseEntity<?> status(@PathVariable UUID id) {
        String s = statusService.get(id);
        return ResponseEntity.ok(Map.of("id", id, "status", s));
    }

}
