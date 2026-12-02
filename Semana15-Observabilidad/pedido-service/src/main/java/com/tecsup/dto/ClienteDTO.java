package com.tecsup.dto;

import lombok.Data;

// Datos del cliente que llegan desde cliente-service
@Data
public class ClienteDTO {

    private Long id;

    private String nombre;

    private String apellidos;

}
