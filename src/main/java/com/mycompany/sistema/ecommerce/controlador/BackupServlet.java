package com.mycompany.sistema.ecommerce.controlador;

import com.mycompany.sistema.ecommerce.util.BackupMongoUtil;
import com.mycompany.sistema.ecommerce.util.BackupPostgresUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.MultipartConfig;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.Part;
import java.io.IOException;
import java.io.InputStream;
import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;
import java.sql.SQLException;
import java.time.LocalDate;

/*
    Backup y restauracion COMPLETA de la base de datos (seccion "Base de
    datos" del modulo de Reportes). A diferencia de ExportServlet (que
    exporta consultas/subconjuntos filtrados de solo lectura), este
    servlet mueve la base ENTERA: el backup sirve para restaurarla tal
    cual, y la restauracion REEMPLAZA todo el contenido actual.

    Protegido por RolFilter: solo Admin puede acceder (mismo criterio que
    /reportes y /exportar).

    Rutas:
      GET  /backup?tipo=sql|mongo                              -> descarga el dump completo
      POST /backup?tipo=sql|mongo (multipart, campo "archivo") -> restaura
           ese dump, reemplazando todo el contenido actual de esa base.
 */
@WebServlet(name = "BackupServlet", urlPatterns = {"/backup"})
@MultipartConfig(maxFileSize = 50L * 1024 * 1024) // hasta 50 MB por archivo de backup
public class BackupServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String tipo = request.getParameter("tipo");
        String fecha = LocalDate.now().toString();

        try {
            if ("sql".equals(tipo)) {
                descargar(response, "backup_postgres_" + fecha + ".sql", BackupPostgresUtil.generarDump());
            } else if ("mongo".equals(tipo)) {
                descargar(response, "backup_mongo_" + fecha + ".json", BackupMongoUtil.generarDump());
            } else {
                response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Tipo de backup invalido.");
            }
        } catch (SQLException e) {
            response.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR,
                    "Error al generar el backup: " + e.getMessage());
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String tipo = request.getParameter("tipo");
        String resultado;
        boolean ok = true;

        try {
            Part parte = request.getPart("archivo");
            if (parte == null || parte.getSize() == 0) {
                enviarResultado(response, false, "No se selecciono ningun archivo.");
                return;
            }
            String contenido;
            try (InputStream in = parte.getInputStream()) {
                contenido = new String(in.readAllBytes(), StandardCharsets.UTF_8);
            }

            if ("sql".equals(tipo)) {
                BackupPostgresUtil.restaurarDump(contenido);
                resultado = "Base de datos PostgreSQL restaurada correctamente.";
            } else if ("mongo".equals(tipo)) {
                BackupMongoUtil.restaurarDump(contenido);
                resultado = "Base de datos MongoDB restaurada correctamente.";
            } else {
                enviarResultado(response, false, "Tipo de backup invalido.");
                return;
            }
        } catch (SQLException e) {
            ok = false;
            resultado = "Error al restaurar: " + e.getMessage()
                    + " (no se aplico ningun cambio, la restauracion es todo o nada).";
        } catch (RuntimeException e) {
            ok = false;
            resultado = "El archivo no tiene un formato valido: " + e.getMessage();
        }

        enviarResultado(response, ok, resultado);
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

    // Respuesta simple en JSON para que el formulario de restauracion
    // (enviado via fetch, ver reportes.jsp) pueda mostrar el resultado
    // sin recargar la pagina.
    private void enviarResultado(HttpServletResponse response, boolean ok, String mensaje) throws IOException {
        response.setContentType("application/json; charset=UTF-8");
        String json = "{\"ok\": " + ok + ", \"mensaje\": \"" + mensaje.replace("\"", "'") + "\"}";
        try (PrintWriter out = response.getWriter()) {
            out.write(json);
        }
    }
}