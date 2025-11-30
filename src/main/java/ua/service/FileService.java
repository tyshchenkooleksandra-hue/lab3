package ua.service;

import com.fasterxml.jackson.annotation.JsonAutoDetect; // Імпорт
import com.fasterxml.jackson.annotation.PropertyAccessor; // Імпорт
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.dataformat.yaml.YAMLFactory;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import ua.exception.DataSerializationException;

import java.io.File;
import java.io.IOException;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

public class FileService<T> {
    private static final Logger LOGGER = Logger.getLogger(FileService.class.getName());
    private final ObjectMapper jsonMapper;
    private final ObjectMapper yamlMapper;

    public FileService() {
        // --- Налаштування JSON ---
        this.jsonMapper = new ObjectMapper();
        this.jsonMapper.registerModule(new JavaTimeModule());
        this.jsonMapper.enable(SerializationFeature.INDENT_OUTPUT);

        // ГОЛОВНА ЗМІНА: Глобально ігноруємо сеттери/гетери, читаємо тільки поля
        this.jsonMapper.setVisibility(PropertyAccessor.FIELD, JsonAutoDetect.Visibility.ANY);
        this.jsonMapper.setVisibility(PropertyAccessor.GETTER, JsonAutoDetect.Visibility.NONE);
        this.jsonMapper.setVisibility(PropertyAccessor.SETTER, JsonAutoDetect.Visibility.NONE);
        this.jsonMapper.setVisibility(PropertyAccessor.IS_GETTER, JsonAutoDetect.Visibility.NONE);

        // --- Налаштування YAML ---
        this.yamlMapper = new ObjectMapper(new YAMLFactory());
        this.yamlMapper.registerModule(new JavaTimeModule());

        // Те саме для YAML
        this.yamlMapper.setVisibility(PropertyAccessor.FIELD, JsonAutoDetect.Visibility.ANY);
        this.yamlMapper.setVisibility(PropertyAccessor.GETTER, JsonAutoDetect.Visibility.NONE);
        this.yamlMapper.setVisibility(PropertyAccessor.SETTER, JsonAutoDetect.Visibility.NONE);
        this.yamlMapper.setVisibility(PropertyAccessor.IS_GETTER, JsonAutoDetect.Visibility.NONE);
    }

    public void save(List<T> data, String filePath) {
        ObjectMapper mapper = getMapper(filePath);
        try {
            mapper.writeValue(new File(filePath), data);
            LOGGER.info("Saved " + data.size() + " items to " + filePath);
        } catch (IOException e) {
            LOGGER.log(Level.SEVERE, "Save failed: " + filePath, e);
            throw new DataSerializationException("Save failed", e);
        }
    }

    public List<T> load(String filePath, TypeReference<List<T>> typeRef) {
        ObjectMapper mapper = getMapper(filePath);
        try {
            List<T> data = mapper.readValue(new File(filePath), typeRef);
            LOGGER.info("Loaded " + data.size() + " items from " + filePath);
            return data;
        } catch (IOException e) {
            LOGGER.log(Level.SEVERE, "Load failed: " + filePath, e);
            throw new DataSerializationException("Load failed", e);
        }
    }

    private ObjectMapper getMapper(String filePath) {
        return filePath.endsWith(".yaml") || filePath.endsWith(".yml") ? yamlMapper : jsonMapper;
    }
}