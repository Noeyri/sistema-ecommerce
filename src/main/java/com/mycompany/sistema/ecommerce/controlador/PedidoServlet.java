package com.mycompany.sistema.ecommerce.controlador;

import com.mycompany.sistema.ecommerce.dao.DetallePedidoDAO;
import com.mycompany.sistema.ecommerce.dao.DetallePedidoDAOImpl;
import com.mycompany.sistema.ecommerce.dao.PedidoDAO;
import com.mycompany.sistema.ecommerce.dao.PedidoDAOImpl;
import com.mycompany.sistema.ecommerce.modelo.Pedido;
import com.mycompany.sistema.ecommerce.modelo.Usuario;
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
 * Historial de pedidos del Cliente (tablas PostgreSQL "pedidos" y
 * "detalle_pedido"). La creacion de pedidos ahora se hace desde el
 * Carrito (ver CarritoServlet); este servlet solo lista, muestra el
 * detalle y permite eliminar los pedidos DEL PROPIO cliente en sesion.
 *
 * Protegido por RolFilter: solo un Cliente (no Admin) puede llegar aca,
 * y cada accion valida ademas que el pedido pertenezca al usuario en
 * sesion, para que nadie pueda ver o borrar pedidos ajenos por URL.
 *
 * Rutas:
 *   GET  /pedidos                        -> lista los pedidos del cliente en sesion
 *   GET  /pedidos?accion=detalle&id=..   -> detalle de un pedido propio
 *   GET  /pedidos?accion=eliminar&id=..  -> elimina un pedido propio
 */
@WebServlet(name = "PedidoServlet", urlPatterns = {"/pedidos"})
public class PedidoServlet extends HttpServlet {

    private final PedidoDAO pedidoDAO = new PedidoDAOImpl();
    private final DetallePedidoDAO detalleDAO = new DetallePedidoDAOImpl();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        Usuario usuarioSesion = usuarioEnSesion(request);
        if (usuarioSesion == null) {
            response.sendRedirect(request.getContextPath() + "/vistas/login.jsp");
            return;
        }

        String accion = request.getParameter("accion");
        if (accion == null) {
            accion = "listar";
        }

        try {
            switch (accion) {
                case "eliminar": {
                    int idEliminar = Integer.parseInt(request.getParameter("id"));
                    Pedido pedido = pedidoDAO.buscarPorId(idEliminar);
                    if (pedido != null && pedido.getIdUsuario() == usuarioSesion.getIdUsuario()) {
                        detalleDAO.eliminarPorPedido(idEliminar);
                        pedidoDAO.eliminar(idEliminar);
                    }
                    response.sendRedirect(request.getContextPath() + "/pedidos");
                    break;
                }

                case "detalle": {
                    int idPedido = Integer.parseInt(request.getParameter("id"));
                    Pedido pedido = pedidoDAO.buscarPorId(idPedido);
                    if (pedido == null || pedido.getIdUsuario() != usuarioSesion.getIdUsuario()) {
                        request.setAttribute("error", "No se encontro el pedido solicitado.");
                        listar(request, response, usuarioSesion);
                        return;
                    }
                    pedido.setDetalles(detalleDAO.listarPorPedido(idPedido));
                    request.setAttribute("pedido", pedido);
                    request.getRequestDispatcher("/vistas/pedido/listaPedidos.jsp")
                            .forward(request, response);
                    break;
                }

                case "listar":
                default:
                    listar(request, response, usuarioSesion);
                    break;
            }
        } catch (SQLException e) {
            request.setAttribute("error", "Error de base de datos: " + e.getMessage());
            listar(request, response, usuarioSesion);
        } catch (NumberFormatException e) {
            request.setAttribute("error", "Id invalido.");
            listar(request, response, usuarioSesion);
        }
    }

    private void listar(HttpServletRequest request, HttpServletResponse response, Usuario usuarioSesion)
            throws ServletException, IOException {
        try {
            request.setAttribute("pedidos", pedidoDAO.listarPorUsuario(usuarioSesion.getIdUsuario()));
        } catch (SQLException e) {
            request.setAttribute("error", "Error al listar pedidos: " + e.getMessage());
        }
        RequestDispatcher rd = request.getRequestDispatcher("/vistas/pedido/listaPedidos.jsp");
        rd.forward(request, response);
    }

    private Usuario usuarioEnSesion(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        return (session != null) ? (Usuario) session.getAttribute("usuario") : null;
    }
}
