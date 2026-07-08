package com.mycompany.sistema.ecommerce.util;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

public class ConfigLoader {

    private static final Properties PROPIEDADES = new Properties();
    private static final String ARCHIVO = "config.properties";

    static {
        try (InputStream in = ConfigLoader.class.getClassLoader().getResourceAsStream(ARCHIVO)) {
            if (in != null) {
                PROPIEDADES.load(in);
            }
        } catch (IOException e) {
            System.err.println("ConfigLoader: no se pudo leer " + ARCHIVO + " - " + e.getMessage());
        }
    }

    private ConfigLoader() {
        // Clase utilitaria: no se instancia
    }

    public static String get(String clave, String valorPorDefecto) {
        return PROPIEDADES.getProperty(clave, valorPorDefecto);
    }
}