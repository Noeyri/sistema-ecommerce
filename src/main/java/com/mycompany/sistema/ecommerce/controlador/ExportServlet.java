package com.mycompany.sistema.ecommerce.controlador;

import com.mycompany.sistema.ecommerce.dao.UsuarioDAO;
import com.mycompany.sistema.ecommerce.dao.UsuarioDAOImpl;
import com.mycompany.sistema.ecommerce.dao.UsuarioInfoDAO;
import com.mycompany.sistema.ecommerce.dao.UsuarioInfoDAOImpl;
import com.mycompany.sistema.ecommerce.modelo.Usuario;
import com.mycompany.sistema.ecommerce.servicio.IntegracionServicio;
import com.mycompany.sistema.ecommerce.util.ReporteExportUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import org.bson.Document;

/*
    Descargas del modulo de Reportes (ver /reportes y reportes.jsp):

      GET /exportar?tipo=clientesSql              -> backup .sql de los usuarios con rol = 'Cliente'
      GET /exportar?tipo=clientesMongo             -> backup .json (Mongo Extended JSON) de esos mismos clientes
      GET /exportar?tipo=productosSql&vista=..     -> consulta .sql de la vista actual de Productos
      GET /exportar?tipo=productosMongo&vista=..   -> pipeline .txt equivalente en Mongo de esa misma vista
      GET /exportar?tipo=perfilUsuario&id=..       -> JSON combinado (PostgreSQL + MongoDB) del perfil de UN usuario

    Protegido por RolFilter: solo Admin puede acceder (mismo criterio que
    /reportes). Es de solo lectura: no modifica ningun dato, solo arma el
    archivo de texto y lo entrega como adjunto descargable.
 */
@WebServlet(name = "ExportServlet", urlPatterns = {"/exportar"})
public class ExportServlet extends HttpServlet {

    private final UsuarioDAO usuarioDAO = new UsuarioDAOImpl();
    private final UsuarioInfoDAO usuarioInfoDAO = new UsuarioInfoDAOImpl();
    private final IntegracionServicio integracionServicio = new IntegracionServicio();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String tipo = request.getParameter("tipo");
        String vista = request.getParameter("vista");
        if (vista == null || vista.isBlank()) {
            vista = "total";
        }
        String fecha = LocalDate.now().toString();

        try {
            switch (tipo == null ? "" : tipo) {
                case "clientesSql":
                    descargar(response, "backup_clientes_" + fecha + ".sql",
                            ReporteExportUtil.backupClientesSql(usuarioDAO.listarClientesConPassword()));
                    break;

                case "clientesMongo": {
                    List<Usuario> clientes = usuarioDAO.listarClientes();
                    List<Integer> ids = new ArrayList<>();
                    for (Usuario c : clientes) {
                        ids.add(c.getIdUsuario());
                    }
                    List<Document> documentos = usuarioInfoDAO.listarDocumentosPorIds(ids);
                    descargar(response, "backup_clientes_" + fecha + ".json",
                            ReporteExportUtil.backupClientesMongo(documentos));
                    break;
                }

                case "productosSql":
                    descargar(response, "productos_" + vista + "_" + fecha + ".sql",
                            ReporteExportUtil.consultaProductosSql(vista));
                    break;

                case "productosMongo":
                    descargar(response, "productos_" + vista + "_" + fecha + ".txt",
                            ReporteExportUtil.consultaProductosMongo(vista));
                    break;

                case "perfilUsuario": {
                    String idParam = request.getParameter("id");
                    int idUsuario;
                    try {
                        idUsuario = Integer.parseInt(idParam);
                    } catch (NumberFormatException e) {
                        response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Id de usuario invalido.");
                        return;
                    }
                    IntegracionServicio.PerfilUsuario perfil = integracionServicio.obtenerPerfilCompleto(idUsuario);
                    if (perfil == null) {
                        response.sendError(HttpServletResponse.SC_NOT_FOUND, "No se encontro el usuario solicitado.");
                        return;
                    }
                    descargar(response, ReporteExportUtil.nombreArchivoPerfil(perfil.getUsuario()),
                            ReporteExportUtil.perfilUsuarioJson(perfil.getUsuario(), perfil.getInfo()));
                    break;
                }

                default:
                    response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Tipo de exportacion invalido.");
            }
        } catch (SQLException e) {
            response.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR,
                    "Error al generar la exportacion: " + e.getMessage());
        }
    }

    private void descargar(HttpServletResponse response, String nombreArchivo, String contenido) throws IOException {
        response.setContentType("text/plain; charset=UTF-8");
        response.setHeader("Content-Disposition", "attachment; filename=\"" + nombreArchivo + "\"");
        byte[] bytes = contenido.getBytes(StandardCharsets.UTF_8);
        response.setContentLength(bytes.length);
        try (PrintWriter out = response.getWriter()) {
            out.write(contenido);
        }
    }
}