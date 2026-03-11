package com.proyecto.ing.software.model;

import lombok.*;
import org.springframework.data.annotation.Id;
import org.springframework.data.redis.core.RedisHash;

@RedisHash("usuarios")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@ToString
public class UsuarioCache {

    @Id
    private Long id;

    private String nombre;
    private String email;
    private Integer edad;
}