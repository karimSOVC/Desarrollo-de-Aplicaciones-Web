package com.tecsup.services;

import com.tecsup.client.ClienteClient;
import com.tecsup.client.ProductoClient;
import com.tecsup.dto.ClienteDTO;
import com.tecsup.dto.PedidoRespuestaDTO;
import com.tecsup.dto.ProductoDTO;
import com.tecsup.exception.ResourceNotFoundException;
import com.tecsup.model.Pedido;
import com.tecsup.repository.PedidoRepository;
import feign.FeignException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Service
public class PedidoService {

    @Autowired
    private PedidoRepository repository;

    @Autowired
    private ClienteClient clienteClient;

    @Autowired
    private ProductoClient productoClient;

    @Autowired
    private ClienteCircuitService clienteCircuitService;

    @Autowired
    private ProductoCircuitService productoCircuitService;

    private List<String> estados = List.of("PENDIENTE", "ATENDIDO", "ANULADO");

    // lista los pedidos con los datos del cliente y del producto
    public List<PedidoRespuestaDTO> listar() {

        List<PedidoRespuestaDTO> lista = new ArrayList<>();

        for (Pedido pedido : repository.findAll()) {
            lista.add(armarRespuesta(pedido));
        }

        return lista;
    }

    public Pedido registrar(Pedido pedido) {

        // antes de guardar, se verifica que el cliente y el producto existan
        obtenerCliente(pedido.getClienteId());
        obtenerProducto(pedido.getProductoId());

        pedido.setFecha(LocalDate.now());
        pedido.setEstado("PENDIENTE");
        return repository.save(pedido);
    }

    public PedidoRespuestaDTO obtener(Long id) {

        // 1. buscar el pedido en su propia base de datos
        Pedido pedido = repository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Pedido no encontrado con id: " + id));

        return armarRespuesta(pedido);
    }

    // obtiene el cliente y el producto con Circuit Breaker y arma la respuesta
    private PedidoRespuestaDTO armarRespuesta(Pedido pedido) {

        ClienteDTO cliente =
                clienteCircuitService.obtenerCliente(pedido.getClienteId());

        ProductoDTO producto =
                productoCircuitService.obtenerProducto(pedido.getProductoId());

        PedidoRespuestaDTO respuesta = new PedidoRespuestaDTO();
        respuesta.setId(pedido.getId());
        respuesta.setCantidad(pedido.getCantidad());
        respuesta.setFecha(pedido.getFecha());
        respuesta.setEstado(pedido.getEstado());
        respuesta.setCliente(cliente);
        respuesta.setProducto(producto);
        return respuesta;
    }

    // el pedido no se elimina: solo cambia de estado
    public Pedido cambiarEstado(Long id, String estado) {

        if (!estados.contains(estado)) {
            throw new IllegalArgumentException(
                    "Estado no valido. Use: PENDIENTE, ATENDIDO o ANULADO");
        }

        Pedido pedido = repository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Pedido no encontrado con id: " + id));

        pedido.setEstado(estado);
        return repository.save(pedido);
    }

    private ClienteDTO obtenerCliente(Long clienteId) {
        try {
            return clienteClient.obtenerCliente(clienteId);
        } catch (FeignException.NotFound e) {
            throw new ResourceNotFoundException("Cliente no encontrado con id: " + clienteId);
        }
    }

    private ProductoDTO obtenerProducto(Long productoId) {
        try {
            return productoClient.obtenerProducto(productoId);
        } catch (FeignException.NotFound e) {
            throw new ResourceNotFoundException("Producto no encontrado con id: " + productoId);
        }
    }
}
