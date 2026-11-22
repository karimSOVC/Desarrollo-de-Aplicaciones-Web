package com.tecsup.controller;

import com.tecsup.dto.PedidoDTO;
import com.tecsup.dto.PedidoRespuestaDTO;
import com.tecsup.model.Pedido;
import com.tecsup.services.PedidoService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/pedidos")
public class PedidoController {

    @Autowired
    private PedidoService service;

    // Registrar pedido
    @PostMapping
    public ResponseEntity<?> registrar(@Valid @RequestBody PedidoDTO dto) {

        Pedido p = new Pedido();
        p.setClienteId(dto.getClienteId());
        p.setProductoId(dto.getProductoId());
        p.setCantidad(dto.getCantidad());

        return ResponseEntity.status(201).body(service.registrar(p));
    }

    // Listar pedidos
    @GetMapping
    public ResponseEntity<List<PedidoRespuestaDTO>> listar() {
        return ResponseEntity.ok(service.listar());
    }

    // Consultar pedido con los datos del cliente y del producto
    @GetMapping("/{id}")
    public ResponseEntity<PedidoRespuestaDTO> obtener(@PathVariable Long id) {
        return ResponseEntity.ok(service.obtener(id));
    }

    // Cambiar estado (en vez de eliminar), ejemplo: /api/pedidos/1/estado?estado=ATENDIDO
    @PutMapping("/{id}/estado")
    public ResponseEntity<?> cambiarEstado(@PathVariable Long id,
                                           @RequestParam String estado) {
        return ResponseEntity.ok(service.cambiarEstado(id, estado));
    }
}
