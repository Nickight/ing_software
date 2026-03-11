package com.proyecto.ing.software.repository;

import com.proyecto.ing.software.model.UsuarioDocument;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.Optional;

public interface UsuarioMongoRepository extends MongoRepository<UsuarioDocument, String> {

    Optional<UsuarioDocument> findByUsuarioRelacionalId(Long usuarioRelacionalId);
}