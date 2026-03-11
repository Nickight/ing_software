package com.proyecto.ing.software.dto;

import lombok.Data;

@Data
public class UsuarioRequest {
    private String nombre;
    private String email;
    private Integer edad;
}