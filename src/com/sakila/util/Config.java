package com.sakila.util;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

public final class Config {

    /** Propiedades cargadas en memoria. */
    private static final Properties PROPS = new Properties();

    static {
        try (InputStream in = Config.class.getResourceAsStream("/config.properties")) {
            if (in != null) {
                PROPS.load(in);
            }
        } catch (IOException ignored) {
            // se usan los valores por defecto
        }
        File ext = new File(System.getProperty("sakila.config", "config.properties"));
        if (ext.isFile()) {
            try (InputStream in = new FileInputStream(ext)) {
                PROPS.load(in);
            } catch (IOException ignored) {
                // se mantiene lo cargado del JAR
            }
        }
    }

    /** Constructor privado: clase utilitaria. */
    private Config() {
    }

    /**
     * Obtiene un valor de configuración.
     *
     * @param key clave (por ejemplo <code>db.url</code>)
     * @param def valor por defecto si no existe
     * @return valor de la clave o el valor por defecto
     */
    public static String get(String key, String def) {
        String env = System.getenv("SAKILA_" + key.toUpperCase().replace('.', '_').replaceFirst("^DB_", "DB_"));
        if (env != null && !env.isEmpty()) {
            return env;
        }
        return PROPS.getProperty(key, def);
    }

    /**
     * Obtiene un valor entero de configuración.
     *
     * @param key clave
     * @param def valor por defecto
     * @return entero configurado o el valor por defecto si no es válido
     */
    public static int getInt(String key, int def) {
        try {
            return Integer.parseInt(get(key, String.valueOf(def)).trim());
        } catch (NumberFormatException ex) {
            return def;
        }
    }
}
