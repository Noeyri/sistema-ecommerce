package com.mycompany.sistema.ecommerce.conexion;

import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoClients;
import com.mongodb.client.MongoDatabase;
import com.mycompany.sistema.ecommerce.util.ConfigLoader;

public class ConexionMongo {

    private static final String URI = ConfigLoader.get("db.mongo.uri", "mongodb://localhost:27017");
    private static final String DATABASE = ConfigLoader.get("db.mongo.database", "ecommerce");

    private static volatile MongoClient usuario;

    private ConexionMongo() {
        // Clase utilitaria: no se instancia
    }

    private static MongoClient obtenerClienteMongo() {
        if (usuario == null) {
            synchronized (ConexionMongo.class) {
                if (usuario == null) {
                    usuario = MongoClients.create(URI);
                }
            }
        }
        return usuario;
    }

    public static MongoDatabase obtenerBaseDatos() {
        return obtenerClienteMongo().getDatabase(DATABASE);
    }
}