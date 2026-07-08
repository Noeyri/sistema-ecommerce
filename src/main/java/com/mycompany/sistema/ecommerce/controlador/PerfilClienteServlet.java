package com.mycompany.sistema.ecommerce.controlador;

import com.mycompany.sistema.ecommerce.modelo.Cliente;
import com.mycompany.sistema.ecommerce.servicio.IntegracionServicio;
import jakarta.servlet.RequestDispatcher;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import java.sql.SQLException;

/*
 * Perfil integrado del cliente: combina datos relacionales (Cliente +
 * Pedidos, PostgreSQL) con datos no estructurados (Comentarios +
 * Preferencias, MongoDB) usando IntegracionServicio, que ya hace el join
 * por id_cliente entre ambas bases.
 *
 * Rutas:
 *   GET  /perfilCliente            -> perfil del cliente logueado
 *   GET  /perfilCliente?id=..      -> perfil de un cliente especifico (uso admin)
 *   POST /perfilCliente            -> agrega un comentario (accion=comentar)
 *
 */
@WebServlet(name = "PerfilClienteServlet", urlPatterns = {"/perfilCliente"})
public class PerfilClienteServlet extends HttpServlet {

    private final IntegracionServicio integracionServicio = new IntegracionServicio();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        Integer idCliente = resolverIdCliente(request);
        if (idCliente == null) {
            response.sendRedirect(request.getContextPath() + "/vistas/login.jsp");
            return;
        }

        try {
            IntegracionServicio.PerfilCliente perfil = integracionServicio.obtenerPerfilCompleto(idCliente);

            if (perfil == null) {
                request.setAttribute("error", "No se encontro el cliente solicitado.");
            } else {
                request.setAttribute("perfil", perfil);
            }
        } catch (SQLException e) {
            request.setAttribute("error", "Error al cargar el perfil: " + e.getMessage());
        }

        RequestDispatcher rd = request.getRequestDispatcher("/vistas/cliente/perfilCliente.jsp");
        rd.forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        Integer idCliente = resolverIdCliente(request);
        if (idCliente == null) {
            response.sendRedirect(request.getContextPath() + "/vistas/login.jsp");
            return;
        }

        String comentario = request.getParameter("comentario");
        if (comentario != null && !comentario.isBlank()) {
            integracionServicio.agregarComentario(idCliente, comentario.trim());
        }

        response.sendRedirect(request.getContextPath() + "/perfilCliente?id=" + idCliente);
    }

    /**
     * Resuelve el id de cliente a mostrar: si viene por parametro "id" se usa
     * ese (por ejemplo, un admin viendo el perfil de otro cliente); si no,
     * se usa el cliente logueado en sesion.
     */
    private Integer resolverIdCliente(HttpServletRequest request) {
        String idParam = request.getParameter("id");
        if (idParam != null && !idParam.isBlank()) {
            try {
                return Integer.parseInt(idParam);
            } catch (NumberFormatException e) {
                return null;
            }
        }

        HttpSession session = request.getSession(false);
        if (session == null) {
            return null;
        }
        Cliente cliente = (Cliente) session.getAttribute("cliente");
        return (cliente != null) ? cliente.getIdCliente() : null;
    }
}