package com.mycompany.sistema.ecommerce.dao;

import com.mongodb.client.MongoCollection;
import com.mycompany.sistema.ecommerce.conexion.ConexionMongo;
import com.mycompany.sistema.ecommerce.modelo.UsuarioInfo;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import org.bson.Document;
import org.bson.conversions.Bson;

import static com.mongodb.client.model.Filters.eq;
import static com.mongodb.client.model.Updates.pull;
import static com.mongodb.client.model.Updates.push;

public class UsuarioInfoDAOImpl implements UsuarioInfoDAO {

    private static final String COLECCION = "usuarios_info";

    private MongoCollection<Document> coleccion() {
        return ConexionMongo.obtenerBaseDatos().getCollection(COLECCION);
    }

    @Override
    public UsuarioInfo buscarPorIdUsuario(int idUsuario) {
        Document doc = coleccion().find(eq("id_usuario", idUsuario)).first();
        if (doc == null) {
            return null;
        }
        return mapearDocumento(doc);
    }

    @Override
    public void guardar(UsuarioInfo info) {
        Document doc = mapearUsuarioInfo(info);
        coleccion().replaceOne(
                eq("id_usuario", info.getIdUsuario()),
                doc,
                new com.mongodb.client.model.ReplaceOptions().upsert(true));
    }

    @Override
    public void agregarComentario(int idUsuario, int idPedido, String texto) {
        String idComentario = java.util.UUID.randomUUID().toString();
        Document nuevoComentario = new Document("id", idComentario)
                .append("idPedido", idPedido)
                .append("texto", texto)
                .append("fecha", new Date());
        Bson filtro = eq("id_usuario", idUsuario);
        Bson actualizacion = push("comentarios", nuevoComentario);
        long modificados = coleccion().updateOne(filtro, actualizacion).getModifiedCount();

        if (modificados == 0) {
            UsuarioInfo info = new UsuarioInfo(idUsuario);
            info.getComentarios().add(new UsuarioInfo.Comentario(idComentario, idPedido, texto, LocalDate.now()));
            guardar(info);
        }
    }

    @Override
    public void eliminarComentario(int idUsuario, String idComentario) {
        Bson filtro = eq("id_usuario", idUsuario);
        Bson actualizacion = pull("comentarios", new Document("id", idComentario));
        coleccion().updateOne(filtro, actualizacion);
    }

    @Override
    public void eliminarPorIdUsuario(int idUsuario) {
        coleccion().deleteOne(eq("id_usuario", idUsuario));
    }

    @Override
    public void actualizarPreferencias(int idUsuario, String idioma, String metodoPago, boolean notificaciones) {
        Bson filtro = eq("id_usuario", idUsuario);
        java.util.List<Bson> updates = new ArrayList<>();
        updates.add(com.mongodb.client.model.Updates.set("preferencias.idioma", idioma));
        updates.add(com.mongodb.client.model.Updates.set("preferencias.notificaciones", notificaciones));
        // metodoPago es exclusivo del Cliente; si viene null (p.ej. lo guarda
        // un Admin, que no gestiona este campo) no se toca el valor actual.
        if (metodoPago != null) {
            updates.add(com.mongodb.client.model.Updates.set("preferencias.metodo_pago", metodoPago));
        } else {
            updates.add(com.mongodb.client.model.Updates.setOnInsert("preferencias.metodo_pago", "Efectivo"));
        }
        updates.add(com.mongodb.client.model.Updates.setOnInsert("id_usuario", idUsuario));
        updates.add(com.mongodb.client.model.Updates.setOnInsert("comentarios", new ArrayList<Document>()));
        Bson actualizacion = com.mongodb.client.model.Updates.combine(updates);
        coleccion().updateOne(filtro, actualizacion,
                new com.mongodb.client.model.UpdateOptions().upsert(true));
    }

    @Override
    public List<Document> listarDocumentosPorIds(List<Integer> idsUsuarios) {
        List<Document> resultado = new ArrayList<>();
        if (idsUsuarios == null || idsUsuarios.isEmpty()) {
            return resultado;
        }
        try (com.mongodb.client.MongoCursor<Document> cursor =
                coleccion().find(com.mongodb.client.model.Filters.in("id_usuario", idsUsuarios)).iterator()) {
            while (cursor.hasNext()) {
                resultado.add(cursor.next());
            }
        }
        return resultado;
    }

    @SuppressWarnings("unchecked")
    private UsuarioInfo mapearDocumento(Document doc) {
        UsuarioInfo info = new UsuarioInfo(doc.getInteger("id_usuario"));

        List<Document> comentariosDoc = (List<Document>) doc.get("comentarios");
        if (comentariosDoc != null) {
            List<UsuarioInfo.Comentario> comentarios = new ArrayList<>();
            for (Document c : comentariosDoc) {
                String id = c.getString("id");
                if (id == null) {
                    id = java.util.UUID.randomUUID().toString();
                }
                comentarios.add(new UsuarioInfo.Comentario(id, obtenerIdPedido(c), c.getString("texto"), convertirAFecha(c.get("fecha"))));
            }
            info.setComentarios(comentarios);
        }

        Document prefDoc = (Document) doc.get("preferencias");
        if (prefDoc != null) {
            info.setPreferencias(new UsuarioInfo.Preferencias(
                    prefDoc.getString("idioma"),
                    prefDoc.getString("metodo_pago"),
                    Boolean.TRUE.equals(prefDoc.getBoolean("notificaciones"))));
        }
        return info;
    }

    private Document mapearUsuarioInfo(UsuarioInfo info) {
        List<Document> comentarios = new ArrayList<>();
        for (UsuarioInfo.Comentario c : info.getComentarios()) {
            String id = (c.getId() != null) ? c.getId() : java.util.UUID.randomUUID().toString();
            comentarios.add(new Document("id", id)
                    .append("idPedido", c.getIdPedido())
                    .append("texto", c.getTexto())
                    .append("fecha", convertirADate(c.getFecha())));
        }
        Document preferencias = new Document("idioma", info.getPreferencias().getIdioma())
                .append("metodo_pago", info.getPreferencias().getMetodoPago())
                .append("notificaciones", info.getPreferencias().isNotificaciones());

        return new Document("id_usuario", info.getIdUsuario())
                .append("comentarios", comentarios)
                .append("preferencias", preferencias);
    }

    private int obtenerIdPedido(Document c) {
        Integer idPedido = c.getInteger("idPedido");
        return (idPedido != null) ? idPedido : 0;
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