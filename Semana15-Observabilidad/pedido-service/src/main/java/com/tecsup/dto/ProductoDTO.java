package com.tecsup.dto;

import lombok.Data;

// Datos del producto que llegan desde producto-service
@Data
public class ProductoDTO {

    private Long id;

    private String nombre;

    private Double precio;

}
