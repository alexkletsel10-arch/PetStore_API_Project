package com.petstore.core.utils;

import java.io.FileInputStream;
import java.io.IOException;
import java.util.Properties;

public class ConfigReader {
    private static final String DEFAULT_ENV = "prod";
    private static Properties properties;

    // Loads src/test/resources/config/<env>.properties
    // env is taken from the system property "env" (for example: -Denv=local), default is "prod"
    private static void loadProperties() {
        String env = System.getProperty("env", DEFAULT_ENV);
        String filePath = "src/test/resources/config/" + env + ".properties";

        properties = new Properties();
        try (FileInputStream file = new FileInputStream(filePath)) {
            properties.load(file);
        } catch (IOException exception) {
            throw new RuntimeException("Could not load config file: " + filePath, exception);
        }
    }

    public static String getProperty(String key) {
        if (properties == null) {
            loadProperties();
        }

        String value = properties.getProperty(key);
        if (value == null) {
            throw new RuntimeException("Property not found in config: " + key);
        }
        return value;
    }
}
