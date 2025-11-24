package org.example.config;

import com.google.gson.Gson;
import com.google.gson.JsonSyntaxException;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;

public final class ConfigLoader {

    private static AppConfig config;

    private ConfigLoader() {
    }

    public static AppConfig getConfig() {
        if (config == null) {
            config = loadConfig();
        }
        return config;
    }

    private static AppConfig loadConfig() {
        Gson gson = new Gson();

        try (InputStream is = ConfigLoader.class
                .getClassLoader()
                .getResourceAsStream("config.json")) {

            if (is == null) {
                throw new IllegalStateException("Config file `config.json` not found in resources.");
            }

            try (InputStreamReader reader = new InputStreamReader(is)) {
                AppConfig cfg = gson.fromJson(reader, AppConfig.class);
                if (cfg == null) {
                    throw new IllegalStateException("Failed to parse config.json: empty config.");
                }
                return cfg;
            }

        } catch (IOException | JsonSyntaxException e) {
            throw new RuntimeException("Failed to load configuration from config.json", e);
        }
    }
}
