package com.mycompany.sistema.ecommerce.util;

import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoCursor;
import com.mongodb.client.MongoDatabase;
import com.mycompany.sistema.ecommerce.conexion.ConexionMongo;
import java.util.ArrayList;
import java.util.List;
import org.bson.Document;
import org.bson.json.JsonWriterSettings;

/*
    Backup y restauracion completa de la base de datos MongoDB: todas las
    colecciones
    Formato del archivo generado: un unico objeto JSON
 */
public final class BackupMongoUtil {

    private static final JsonWriterSettings JSON_SETTINGS = JsonWriterSettings.builder()
            .indent(true)
            .build();

    private BackupMongoUtil() {
        // Clase utilitaria: no se instancia
    }

    public static String generarDump() {
        MongoDatabase db = ConexionMongo.obtenerBaseDatos();
        Document raiz = new Document();

        for (String nombreColeccion : db.listCollectionNames()) {
            MongoCollection<Document> coleccion = db.getCollection(nombreColeccion);
            List<Document> documentos = new ArrayList<>();
            try (MongoCursor<Document> cursor = coleccion.find().iterator()) {
                while (cursor.hasNext()) {
                    documentos.add(cursor.next());
                }
            }
            raiz.append(nombreColeccion, documentos);
        }

        return raiz.toJson(JSON_SETTINGS);
    }

    /*
        Restaura el dump: por cada coleccion presente en el JSON, borra
        por completo la coleccion existente (drop) y vuelve a insertar
        todos sus documentos (todo o nada POR COLECCION; Mongo no ofrece
        transacciones multi-coleccion sin un replica set, asi que esta es
        la unidad de atomicidad disponible aca).
     */
    @SuppressWarnings("unchecked")
    public static void restaurarDump(String contenido) {
        Document raiz = Document.parse(contenido);
        MongoDatabase db = ConexionMongo.obtenerBaseDatos();

        for (String nombreColeccion : raiz.keySet()) {
            List<Document> documentos = (List<Document>) raiz.get(nombreColeccion);
            MongoCollection<Document> coleccion = db.getCollection(nombreColeccion);
            coleccion.drop();
            if (documentos != null && !documentos.isEmpty()) {
                coleccion.insertMany(documentos);
            }
        }
    }
}