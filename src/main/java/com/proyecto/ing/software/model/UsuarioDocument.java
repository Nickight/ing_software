package com.proyecto.ing.software.model;


import lombok.*;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;

@Document(collection = "usuarios")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@ToString
public class UsuarioDocument {

    @Id
    private String id;

    private Long usuarioRelacionalId;

    private String nombre;
    private String email;
    private Integer edad;

    private Instant createdAt;
}
