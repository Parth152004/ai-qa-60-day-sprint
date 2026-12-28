package com.qa.architecture.config;

import java.io.IOException;
import java.io.InputStream;
import java.util.Locale;
import java.util.Properties;

/**
 * Central read-only configuration loader.
 *
 * <p>Precedence (highest to lowest):
 * <ol>
 *   <li>JVM system property passed via Maven CLI (for example, {@code -Dbrowser=edge})</li>
 *   <li>{@code src/test/resources/config.properties} on the classpath</li>
 *   <li>Built-in default value in code</li>
 * </ol>
 */
public final class ConfigManager {

    private static final String CONFIG_FILE = "config.properties";
    private static final Properties PROPERTIES = loadProperties();

    private ConfigManager() {
        // Utility class; prevent instantiation.
    }

    private static Properties loadProperties() {
        Properties props = new Properties();
        try (InputStream stream = ConfigManager.class.getClassLoader().getResourceAsStream(CONFIG_FILE)) {
            if (stream != null) {
                props.load(stream);
            }
        } catch (IOException ex) {
            throw new IllegalStateException("Failed to load " + CONFIG_FILE + " from classpath", ex);
        }
        return props;
    }

    public static String get(String key, String defaultValue) {
        String systemValue = System.getProperty(key);
        if (systemValue != null && !systemValue.isBlank()) {
            return systemValue.trim();
        }
        String fileValue = PROPERTIES.getProperty(key);
        if (fileValue != null && !fileValue.isBlank()) {
            return fileValue.trim();
        }
        return defaultValue;
    }

    public static String getBrowser() {
        return get("browser", "chrome").toLowerCase(Locale.ROOT);
    }

    public static boolean isHeadless() {
        return Boolean.parseBoolean(get("headless", "true"));
    }

    public static String getBaseUrl() {
        return get("baseUrl", "local");
    }

    public static boolean usesLocalDemoApp() {
        return "local".equalsIgnoreCase(getBaseUrl());
    }

    public static int getExplicitWaitSeconds() {
        return getPositiveInt("explicitWaitSeconds", 10);
    }

    public static int getPageLoadTimeoutSeconds() {
        return getPositiveInt("pageLoadTimeoutSeconds", 20);
    }

    private static int getPositiveInt(String key, int defaultValue) {
        String raw = get(key, String.valueOf(defaultValue));
        try {
            int parsed = Integer.parseInt(raw);
            if (parsed <= 0) {
                throw new IllegalArgumentException(key + " must be > 0, got: " + parsed);
            }
            return parsed;
        } catch (NumberFormatException ex) {
            throw new IllegalArgumentException("Invalid integer for " + key + ": '" + raw + "'", ex);
        }
    }
}
