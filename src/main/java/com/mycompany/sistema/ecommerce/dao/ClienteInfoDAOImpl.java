package com.mycompany.sistema.ecommerce.dao;

import com.mongodb.client.MongoCollection;
import com.mycompany.sistema.ecommerce.conexion.ConexionMongo;
import com.mycompany.sistema.ecommerce.modelo.ClienteInfo;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import org.bson.Document;
import org.bson.conversions.Bson;

import static com.mongodb.client.model.Filters.eq;
import static com.mongodb.client.model.Updates.push;

public class ClienteInfoDAOImpl implements ClienteInfoDAO {

    private static final String COLECCION = "clientes_info";

    private MongoCollection<Document> coleccion() {
        return ConexionMongo.obtenerBaseDatos().getCollection(COLECCION);
    }

    @Override
    public ClienteInfo buscarPorIdCliente(int idCliente) {
        Document doc = coleccion().find(eq("id_cliente", idCliente)).first();
        if (doc == null) {
            return null;
        }
        return mapearDocumento(doc);
    }

    @Override
    public void guardar(ClienteInfo info) {
        Document doc = mapearClienteInfo(info);
        coleccion().replaceOne(
                eq("id_cliente", info.getIdCliente()),
                doc,
                new com.mongodb.client.model.ReplaceOptions().upsert(true));
    }

    @Override
    public void agregarComentario(int idCliente, String texto) {
        Document nuevoComentario = new Document("texto", texto).append("fecha", new Date());
        Bson filtro = eq("id_cliente", idCliente);
        Bson actualizacion = push("comentarios", nuevoComentario);
        long modificados = coleccion().updateOne(filtro, actualizacion).getModifiedCount();

        if (modificados == 0) {
            ClienteInfo info = new ClienteInfo(idCliente);
            info.getComentarios().add(new ClienteInfo.Comentario(texto, LocalDate.now()));
            guardar(info);
        }
    }

    @Override
    public void eliminarPorIdCliente(int idCliente) {
        coleccion().deleteOne(eq("id_cliente", idCliente));
    }

    @SuppressWarnings("unchecked")
    private ClienteInfo mapearDocumento(Document doc) {
        ClienteInfo info = new ClienteInfo(doc.getInteger("id_cliente"));

        List<Document> comentariosDoc = (List<Document>) doc.get("comentarios");
        if (comentariosDoc != null) {
            List<ClienteInfo.Comentario> comentarios = new ArrayList<>();
            for (Document c : comentariosDoc) {
                comentarios.add(new ClienteInfo.Comentario(c.getString("texto"), convertirAFecha(c.get("fecha"))));
            }
            info.setComentarios(comentarios);
        }

        Document prefDoc = (Document) doc.get("preferencias");
        if (prefDoc != null) {
            info.setPreferencias(new ClienteInfo.Preferencias(
                    prefDoc.getString("idioma"),
                    prefDoc.getString("metodo_pago"),
                    Boolean.TRUE.equals(prefDoc.getBoolean("notificaciones"))));
        }
        return info;
    }

    private Document mapearClienteInfo(ClienteInfo info) {
        List<Document> comentarios = new ArrayList<>();
        for (ClienteInfo.Comentario c : info.getComentarios()) {
            comentarios.add(new Document("texto", c.getTexto()).append("fecha", convertirADate(c.getFecha())));
        }
        Document preferencias = new Document("idioma", info.getPreferencias().getIdioma())
                .append("metodo_pago", info.getPreferencias().getMetodoPago())
                .append("notificaciones", info.getPreferencias().isNotificaciones());

        return new Document("id_cliente", info.getIdCliente())
                .append("comentarios", comentarios)
                .append("preferencias", preferencias);
    }

    private LocalDate convertirAFecha(Object valor) {
        if (valor instanceof Date fecha) {
            return fecha.toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
        }
        return null;
    }

    private Date convertirADate(LocalDate fecha) {
        if (fecha == null) {
            return new Date();
        }
        return Date.from(fecha.atStartOfDay(ZoneId.systemDefault()).toInstant());
    }
}