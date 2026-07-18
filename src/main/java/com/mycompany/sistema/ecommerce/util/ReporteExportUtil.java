package com.mycompany.sistema.ecommerce.util;

import com.mycompany.sistema.ecommerce.dao.DetallePedidoDAOImpl;
import com.mycompany.sistema.ecommerce.modelo.Usuario;
import com.mycompany.sistema.ecommerce.modelo.UsuarioInfo;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import org.bson.Document;
import org.bson.json.JsonWriterSettings;

/*
    Genera el TEXTO de los archivos descargables del modulo de Reportes:

     - Respaldo (backup) de Clientes en SQL y en NoSQL (Mongo Extended JSON).
     - La consulta SQL (y su equivalente conceptual en Mongo) usada para
       generar la vista actual de la tabla "Productos".

    Separado de ReporteServlet/ExportServlet para que la construccion de
    texto no se mezcle con el manejo de la request/response HTTP.
 */
public final class ReporteExportUtil {

    private static final DateTimeFormatter FECHA_ISO = DateTimeFormatter.ISO_LOCAL_DATE;
    private static final JsonWriterSettings JSON_SETTINGS = JsonWriterSettings.builder()
            .indent(true)
            .build();

    private ReporteExportUtil() {
        // Clase utilitaria: no se instancia
    }

    /*
        Backup SQL de los clientes: una sentencia INSERT por cada usuario
        con rol = 'Cliente' (incluye el hash de password, tal cual esta
        guardado, para que el archivo sirva como respaldo real y no solo
        como reporte de lectura).
     */
    public static String backupClientesSql(List<Usuario> clientes) {
        StringBuilder sb = new StringBuilder();
        sb.append("-- Respaldo de clientes (usuarios.rol = 'Cliente')\n");
        sb.append("-- Generado por el modulo de Reportes. NO incluye usuarios Admin.\n");
        sb.append("-- Total de clientes: ").append(clientes.size()).append("\n\n");

        for (Usuario c : clientes) {
            sb.append("INSERT INTO usuarios (id_usuario, nombre, email, telefono, password, rol, fecha_registro) VALUES (")
                    .append(c.getIdUsuario()).append(", ")
                    .append(sqlString(c.getNombre())).append(", ")
                    .append(sqlString(c.getEmail())).append(", ")
                    .append(sqlString(c.getTelefono())).append(", ")
                    .append(sqlString(c.getPassword())).append(", ")
                    .append(sqlString(c.getRol())).append(", ")
                    .append(c.getFechaRegistro() != null ? "'" + c.getFechaRegistro().format(FECHA_ISO) + "'" : "NULL")
                    .append(");\n");
        }
        return sb.toString();
    }

    /*
      Backup NoSQL de los clientes: los documentos de Mongo
      "usuarios_info" (comentarios, preferencias) de esos mismos
      clientes, en formato Extended JSON (igual al que produce
      mongoexport), filtrados por id_usuario segun los ids que vienen
      de PostgreSQL.
     */
    public static String backupClientesMongo(List<Document> documentos) {
        StringBuilder sb = new StringBuilder();
        sb.append("[\n");
        for (int i = 0; i < documentos.size(); i++) {
            sb.append(documentos.get(i).toJson(JSON_SETTINGS));
            if (i < documentos.size() - 1) {
                sb.append(",");
            }
            sb.append("\n");
        }
        sb.append("]\n");
        return sb.toString();
    }

    /*
      Texto de la consulta SQL usada para generar la vista actual de la
      tabla "Productos" (reutiliza el MISMO texto que ejecuta
      DetallePedidoDAOImpl, para que el archivo exportado nunca quede
      desincronizado de lo que realmente se ejecuta).
     */
    public static String consultaProductosSql(String vista) {
        String sql;
        String titulo;
        switch (vista) {
            case "mas":
                sql = DetallePedidoDAOImpl.SQL_VENTAS_MAS_VENDIDOS;
                titulo = "Productos mas vendidos (top 3)";
                break;
            case "menos":
                sql = DetallePedidoDAOImpl.SQL_VENTAS_MENOS_VENDIDOS;
                titulo = "Productos menos vendidos (bottom 3)";
                break;
            default:
                sql = DetallePedidoDAOImpl.SQL_VENTAS_TOTAL;
                titulo = "Todos los productos";
                break;
        }
        return "-- " + titulo + "\n"
                + "-- Consulta PostgreSQL ejecutada por el modulo de Reportes:\n\n"
                + sql + ";\n";
    }

    /*
        Equivalente CONCEPTUAL en MongoDB (pipeline de agregacion) de la
        consulta anterior. Los productos y sus ventas viven unicamente en
        PostgreSQL en este sistema (no hay coleccion Mongo equivalente),
        asi que este archivo es de referencia/documentacion -- por ejemplo
        para portar el reporte si algun dia "productos"/"detalle_pedido"
        se migraran a Mongo -- y no se ejecuta contra ninguna base real.
     */
    public static String consultaProductosMongo(String vista) {
        String sort;
        String limit = "";
        String titulo;
        switch (vista) {
            case "mas":
                sort = "{ \"$sort\": { \"total_cantidad\": -1 } }";
                limit = ",\n  { \"$limit\": 3 }";
                titulo = "Productos mas vendidos (top 3)";
                break;
            case "menos":
                sort = "{ \"$sort\": { \"total_cantidad\": 1 } }";
                limit = ",\n  { \"$limit\": 3 }";
                titulo = "Productos menos vendidos (bottom 3)";
                break;
            default:
                sort = "{ \"$sort\": { \"nombre\": 1 } }";
                titulo = "Todos los productos";
                break;
        }

        return "// " + titulo + "\n"
                + "// Equivalente conceptual en MongoDB (pipeline de agregacion).\n"
                + "// NOTA: en este sistema \"productos\" y \"detalle_pedido\" viven en\n"
                + "// PostgreSQL, no en Mongo; este pipeline es solo de referencia/\n"
                + "// documentacion y no corresponde a ninguna coleccion real.\n\n"
                + "db.productos.aggregate([\n"
                + "  {\n"
                + "    \"$lookup\": {\n"
                + "      \"from\": \"detalle_pedido\",\n"
                + "      \"localField\": \"id_producto\",\n"
                + "      \"foreignField\": \"id_producto\",\n"
                + "      \"as\": \"detalles\"\n"
                + "    }\n"
                + "  },\n"
                + "  {\n"
                + "    \"$project\": {\n"
                + "      \"nombre\": 1,\n"
                + "      \"total_cantidad\": { \"$sum\": \"$detalles.cantidad\" },\n"
                + "      \"total_subtotal\": { \"$sum\": \"$detalles.subtotal\" }\n"
                + "    }\n"
                + "  },\n"
                + "  " + sort + limit + "\n"
                + "])\n";
    }

    /*
        JSON combinado del perfil de UN usuario: datos relacionales
        (PostgreSQL: nombre, email, telefono, rol, fecha_registro) +
        datos no estructurados (MongoDB: comentarios, preferencias), en
        un unico archivo. Usado por el boton "Exportar perfil" que ve el
        Admin al visitar el perfil de cualquier usuario.
     */
    public static String perfilUsuarioJson(Usuario usuario, UsuarioInfo info) {
        Document raiz = new Document();
        raiz.append("id_usuario", usuario.getIdUsuario());
        raiz.append("nombre", usuario.getNombre());
        raiz.append("email", usuario.getEmail());
        raiz.append("telefono", usuario.getTelefono());
        raiz.append("rol", usuario.getRol());
        raiz.append("fecha_registro", usuario.getFechaRegistro() != null
                ? usuario.getFechaRegistro().format(FECHA_ISO) : null);

        List<Document> comentarios = new ArrayList<>();
        for (UsuarioInfo.Comentario c : info.getComentarios()) {
            comentarios.add(new Document("id", c.getId())
                    .append("idPedido", c.getIdPedido())
                    .append("texto", c.getTexto())
                    .append("fecha", c.getFecha() != null ? c.getFecha().format(FECHA_ISO) : null));
        }
        raiz.append("comentarios", comentarios);

        Document preferencias = new Document("idioma", info.getPreferencias().getIdioma())
                .append("metodo_pago", info.getPreferencias().getMetodoPago())
                .append("notificaciones", info.getPreferencias().isNotificaciones());
        raiz.append("preferencias", preferencias);

        return raiz.toJson(JSON_SETTINGS);
    }

    // Nombre de archivo "usuario_[id_usuario]_[nombre].json", con el
    // nombre saneado (solo letras/numeros/guiones) para que sirva como
    // nombre de archivo en cualquier sistema operativo.
    public static String nombreArchivoPerfil(Usuario usuario) {
        String nombreSaneado = usuario.getNombre() == null ? "usuario"
                : usuario.getNombre().trim()
                        .replaceAll("[^\\p{L}\\p{N}]+", "_")
                        .replaceAll("^_+|_+$", "");
        if (nombreSaneado.isEmpty()) {
            nombreSaneado = "usuario";
        }
        return "usuario_" + usuario.getIdUsuario() + "_" + nombreSaneado + ".json";
    }

    private static String sqlString(String valor) {
        if (valor == null) {
            return "NULL";
        }
        return "'" + valor.replace("'", "''") + "'";
    }
}