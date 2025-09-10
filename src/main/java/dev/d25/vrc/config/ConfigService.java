package dev.d25.vrc.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import dev.d25.vrc.exception.ConfigLoadException;
import dev.d25.vrc.exception.ConfigNotInitializedException;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class ConfigService {
    private static final String CONFIG_FILE_NAME = "config.json";
    private static Config config;
    private static boolean initialized = false;

    // TODO: exceptions
    public static void initialize() throws IllegalStateException, ConfigLoadException {
        if (initialized) {
            throw new IllegalStateException("Config already initialized");
        }

        ObjectMapper objectMapper = new ObjectMapper();
        File externalConfig = new File(CONFIG_FILE_NAME);

        try {
            if (externalConfig.exists()) {
                config = objectMapper.readValue(externalConfig, Config.class);
            } else {
                try (InputStream inputStream = ConfigService.class.getClassLoader()
                        .getResourceAsStream(CONFIG_FILE_NAME)) {

                    if (inputStream == null) {
                        throw new IOException("Default config file not found");
                    }

                    config = objectMapper.readValue(inputStream, Config.class);
                    saveConfig(config);
                }
            }
        } catch (IOException exception) {
            throw new ConfigLoadException("Failed to load config file", exception);
        }

        initialized = true;
    }

    // Сохранение конфигурации
    private static void saveConfig(Config config) throws IOException {
        ObjectMapper objectMapper = new ObjectMapper();
        objectMapper.writerWithDefaultPrettyPrinter()
                .writeValue(new File("config.json"), config);
    }

    public static Config getConfig() throws ConfigNotInitializedException {
        if (!initialized) {
            throw new ConfigNotInitializedException("Config not initialized");
        }
        return config;
    }
}
