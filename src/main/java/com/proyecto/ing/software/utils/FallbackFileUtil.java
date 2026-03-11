package com.proyecto.ing.software.utils;


import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.SneakyThrows;

import java.io.File;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.List;

public class FallbackFileUtil {

    private static final ObjectMapper mapper = new ObjectMapper();

    @SneakyThrows
    public static synchronized <T> void appendToJsonList(String filePath, T element, TypeReference<List<T>> type) {
        File file = new File(filePath);

        if (!file.exists()) {
            file.getParentFile().mkdirs();
            Files.write(file.toPath(), "[]".getBytes());
        }

        List<T> list = mapper.readValue(file, type);

        list.add(element);

        mapper.writerWithDefaultPrettyPrinter().writeValue(file, list);
    }
}