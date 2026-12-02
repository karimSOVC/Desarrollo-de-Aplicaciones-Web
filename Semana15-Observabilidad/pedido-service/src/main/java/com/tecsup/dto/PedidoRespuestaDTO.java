package com.tecsup.dto;

import lombok.Data;

import java.time.LocalDate;

// Respuesta completa: datos del pedido + cliente + producto
@Data
public class PedidoRespuestaDTO {

    private Long id;

    private Integer cantidad;

    private LocalDate fecha;

    private String estado;

    private ClienteDTO cliente;

    private ProductoDTO producto;

}
