package org.example.utils;

import java.io.InputStream;
import java.util.Arrays;
import java.util.List;
import java.util.Properties;
import java.util.stream.Collectors;

public class AppProperties {
    private static final Properties props = new Properties();

    static {
        try (InputStream is = AppProperties.class.getResourceAsStream("/application.properties")) {
            if (is != null)
                props.load(is);
            else
                System.err.println("application.properties introuvable sur le classpath !");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    /**
     * Retourne la valeur d'une propriété, ou la valeur par défaut si absente.
     */
    public static String getProperty(String key, String defaultValue) {
        return props.getProperty(key, defaultValue);
    }

    /**
     * Retourne la valeur d'une propriété ou null si absente.
     */
    public static String getProperty(String key) {
        return props.getProperty(key);
    }

    /**
     * Helpers explicites pour l'admin
     */
    public static String getAdminUser() {
        return props.getProperty("admin.username");
    }

    public static String getAdminPass() {
        return props.getProperty("admin.password");
    }

    /**
     * Liste des niveaux (séparés par virgule) depuis application.properties
     */
    public static List<String> getNiveaux() {
        String v = props.getProperty("niveaux", "");
        return Arrays.stream(v.split(","))
                .map(String::trim)
                .filter(s -> !s.isEmpty())
                .collect(Collectors.toList());
    }
}
