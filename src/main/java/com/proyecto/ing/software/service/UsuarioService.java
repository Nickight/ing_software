package com.proyecto.ing.software.service;


import com.proyecto.ing.software.dto.UsuarioRequest;
import com.proyecto.ing.software.dto.UsuarioResponse;
import com.proyecto.ing.software.model.UsuarioCache;
import com.proyecto.ing.software.model.UsuarioDocument;
import com.proyecto.ing.software.model.UsuarioEntity;
import com.proyecto.ing.software.repository.UsuarioCacheRepository;
import com.proyecto.ing.software.repository.UsuarioJpaRepository;
import com.proyecto.ing.software.repository.UsuarioMongoRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.stream.StreamSupport;

@Service
@RequiredArgsConstructor
public class UsuarioService {

    private final UsuarioJpaRepository usuarioJpaRepository;
    private final UsuarioMongoRepository usuarioMongoRepository;
    private final UsuarioCacheRepository usuarioCacheRepository;

    @Transactional
    public UsuarioResponse crearUsuario(UsuarioRequest request) {

        System.out.println("📥 [REQUEST] Crear usuario: " + request);

        // --- 1. Guardar en MySQL ---
        UsuarioEntity entity = UsuarioEntity.builder()
                .nombre(request.getNombre())
                .email(request.getEmail())
                .edad(request.getEdad())
                .build();

        entity = usuarioJpaRepository.save(entity);
        System.out.println("💾 [MySQL] Guardado: " + entity);

        // --- 2. Guardar en MongoDB ---
        UsuarioDocument doc = UsuarioDocument.builder()
                .usuarioRelacionalId(entity.getId())
                .nombre(entity.getNombre())
                .email(entity.getEmail())
                .edad(entity.getEdad())
                .createdAt(Instant.now())
                .build();

        usuarioMongoRepository.save(doc);
        System.out.println("📘 [MongoDB] Guardado: " + doc);

        // --- 3. Guardar en Redis ---
        UsuarioCache cache = UsuarioCache.builder()
                .id(entity.getId())
                .nombre(entity.getNombre())
                .email(entity.getEmail())
                .edad(entity.getEdad())
                .build();

        usuarioCacheRepository.save(cache);
        System.out.println("🧠 [Redis] Guardado: " + cache);

        System.out.println("✅ Usuario creado correctamente con ID: " + entity.getId());
        System.out.println("----------------------------------------------------------");

        return mapToResponse(entity);
    }


    @Transactional(readOnly = true)
    public UsuarioResponse obtenerUsuario(Long id) {

        System.out.println("🔍 [BUSCAR] ID = " + id);

        return usuarioCacheRepository.findById(id)
                .map(cache -> {
                    System.out.println("🧠 [Redis] Encontrado: " + cache);
                    return UsuarioResponse.builder()
                            .id(cache.getId())
                            .nombre(cache.getNombre())
                            .email(cache.getEmail())
                            .edad(cache.getEdad())
                            .build();
                })
                .orElseGet(() -> {

                    System.out.println("❌ [Redis] No encontrado, buscando en MySQL");

                    UsuarioEntity entity = usuarioJpaRepository.findById(id)
                            .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));

                    System.out.println("💾 [MySQL] Encontrado: " + entity);

                    UsuarioCache cache = UsuarioCache.builder()
                            .id(entity.getId())
                            .nombre(entity.getNombre())
                            .email(entity.getEmail())
                            .edad(entity.getEdad())
                            .build();

                    usuarioCacheRepository.save(cache);
                    System.out.println("🧠 [Redis] Se guardó copia del usuario en cache");

                    return mapToResponse(entity);
                });
    }


    @Transactional(readOnly = true)
    public List<UsuarioResponse> listarUsuarios() {

        // --- MySQL ---
        List<UsuarioEntity> lista = usuarioJpaRepository.findAll();
        System.out.println("📜 [MySQL] Usuarios encontrados: " + lista.size());
        lista.forEach(u -> System.out.println(" - " + u));

        // --- Mongo ---
        List<UsuarioDocument> mongo = usuarioMongoRepository.findAll();
        System.out.println("📘 [MongoDB] Documentos encontrados: " + mongo.size());
        mongo.forEach(d -> System.out.println(" - " + d));

        // --- Redis ---
        Iterable<UsuarioCache> redisIterable = usuarioCacheRepository.findAll();
        List<UsuarioCache> redis = StreamSupport
                .stream(redisIterable.spliterator(), false)
                .toList();

        System.out.println("🧠 [Redis] Registros en cache: " + redis.size());
        redis.forEach(r -> System.out.println(" - " + r));

        // --- return solo MySQL ---
        return lista.stream()
                .map(this::mapToResponse)
                .toList();
    }


    @Transactional
    public UsuarioResponse actualizarUsuario(Long id, UsuarioRequest request) {

        UsuarioEntity entity = usuarioJpaRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));

        entity.setNombre(request.getNombre());
        entity.setEmail(request.getEmail());
        entity.setEdad(request.getEdad());

        entity = usuarioJpaRepository.save(entity);

        // 💡 FIX: variable final para usar en lambda
        final UsuarioEntity usuarioFinal = entity;

        // Actualiza en Mongo
        usuarioMongoRepository.findByUsuarioRelacionalId(id)
                .ifPresent(doc -> {
                    doc.setNombre(usuarioFinal.getNombre());
                    doc.setEmail(usuarioFinal.getEmail());
                    doc.setEdad(usuarioFinal.getEdad());
                    usuarioMongoRepository.save(doc);
                });

        // Actualiza en Redis
        UsuarioCache cache = UsuarioCache.builder()
                .id(entity.getId())
                .nombre(entity.getNombre())
                .email(entity.getEmail())
                .edad(entity.getEdad())
                .build();
        usuarioCacheRepository.save(cache);

        return mapToResponse(entity);
    }


    @Transactional
    public void eliminarUsuario(Long id) {
        usuarioJpaRepository.deleteById(id);

        usuarioMongoRepository.findByUsuarioRelacionalId(id)
                .ifPresent(doc -> usuarioMongoRepository.deleteById(doc.getId()));

        usuarioCacheRepository.deleteById(id);
    }

    private UsuarioResponse mapToResponse(UsuarioEntity entity) {
        return UsuarioResponse.builder()
                .id(entity.getId())
                .nombre(entity.getNombre())
                .email(entity.getEmail())
                .edad(entity.getEdad())
                .build();
    }
}