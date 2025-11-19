package org.example;

import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.util.Properties;

/**
 * DBUtil - charge application.properties de façon sûre et fournit
 * getConnection().
 * Ne fait pas d'Alert JavaFX dans le static block (préférez exceptions
 * contrôlées).
 */
public class DBUtil {
    private static final Properties props = new Properties();
    private static volatile boolean propsLoaded = false;

    private static synchronized void loadPropertiesIfNeeded() {
        if (propsLoaded)
            return;
        try (InputStream is = DBUtil.class.getResourceAsStream("/application.properties")) {
            if (is == null) {
                System.err.println("[DBUtil] application.properties introuvable sur le classpath !");
            } else {
                props.load(is);
            }
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            propsLoaded = true;
        }
    }

    public static String get(String key, String defaultValue) {
        loadPropertiesIfNeeded();
        return props.getProperty(key, defaultValue);
    }

    public static String get(String key) {
        loadPropertiesIfNeeded();
        return props.getProperty(key);
    }

    /**
     * Retourne une Connection. Lance SQLException si la config est incorrecte.
     * L'appelant doit gérer l'exception.
     */
    public static Connection getConnection() throws java.sql.SQLException {
        loadPropertiesIfNeeded();
        String url = props.getProperty("db.url");
        String user = props.getProperty("db.user");
        String pass = props.getProperty("db.password");

        if (url == null || url.trim().isEmpty()) {
            // évite appel à DriverManager.getConnection(null, ...)
            throw new java.sql.SQLException("DB URL is not configured (db.url missing in application.properties)");
        }

        // DriverManager utilisera le driver JDBC (assure-toi d'avoir la dépendance
        // mysql-connector-java)
        if (user == null)
            user = "";
        if (pass == null)
            pass = "";
        return DriverManager.getConnection(url, user, pass);
    }
}
