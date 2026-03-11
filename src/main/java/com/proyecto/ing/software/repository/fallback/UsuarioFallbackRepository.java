package com.proyecto.ing.software.repository.fallback;


import com.fasterxml.jackson.core.type.TypeReference;

import com.proyecto.ing.software.model.UsuarioCache;
import com.proyecto.ing.software.model.UsuarioDocument;
import com.proyecto.ing.software.model.UsuarioEntity;
import com.proyecto.ing.software.utils.FallbackFileUtil;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public class UsuarioFallbackRepository {

    private static final String MYSQL_FALLBACK_PATH = "src/main/resources/fallback/mysql.json";
    private static final String MONGO_FALLBACK_PATH = "src/main/resources/fallback/mongo.json";
    private static final String REDIS_FALLBACK_PATH = "src/main/resources/fallback/redis.json";

    public void saveMySQLFallback(UsuarioEntity entity) {
        FallbackFileUtil.appendToJsonList(
                MYSQL_FALLBACK_PATH,
                entity,
                new TypeReference<List<UsuarioEntity>>() {}
        );
    }

    public void saveMongoFallback(UsuarioDocument doc) {
        FallbackFileUtil.appendToJsonList(
                MONGO_FALLBACK_PATH,
                doc,
                new TypeReference<List<UsuarioDocument>>() {}
        );
    }

    public void saveRedisFallback(UsuarioCache cache) {
        FallbackFileUtil.appendToJsonList(
                REDIS_FALLBACK_PATH,
                cache,
                new TypeReference<List<UsuarioCache>>() {}
        );
    }
}