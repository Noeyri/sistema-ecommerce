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
 * Historial y seguimiento de pedidos (tablas PostgreSQL "pedidos" y
 * "detalle_pedido"). La creacion de pedidos se hace desde el Carrito (ver
 * CarritoServlet); este servlet lista, muestra el detalle, permite al
 * Cliente eliminar sus propios pedidos pendientes, y permite al Admin
 * avanzar el estado de cualquier pedido.
 *
 * Ciclo de vida del pedido: PENDIENTE -> PROCESANDO -> ENTREGADO. Solo
 * cuando esta ENTREGADO el Cliente puede comentar sobre ese pedido en su
 * perfil (ver IntegracionServicio.agregarComentario).
 *
 * Protegido por RolFilter: solo un usuario logueado (Cliente o Admin)
 * puede llegar aca; las reglas finas de que accion puede hacer cada rol
 * se validan aca mismo.
 *
 * Rutas:
 *   GET  /pedidos                                  -> Cliente: sus pedidos. Admin: todos los pedidos.
 *   GET  /pedidos?accion=detalle&id=..              -> detalle de un pedido (propio si es Cliente; cualquiera si es Admin)
 *   GET  /pedidos?accion=eliminar&id=..             -> el Cliente elimina un pedido propio (solo si esta PENDIENTE)
 *   POST /pedidos?accion=actualizarEstado&id=..&nuevoEstado=.. -> el Admin avanza el estado de un pedido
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
                    // Eliminar es exclusivo del Cliente sobre sus propios
                    // pedidos, y solo mientras siguen PENDIENTES (una vez
                    // que el Admin empieza a procesarlo ya no se borra).
                    if (usuarioSesion.isAdmin()) {
                        response.sendRedirect(request.getContextPath() + "/pedidos");
                        return;
                    }
                    int idEliminar = Integer.parseInt(request.getParameter("id"));
                    Pedido pedido = pedidoDAO.buscarPorId(idEliminar);
                    if (pedido != null && pedido.getIdUsuario() == usuarioSesion.getIdUsuario()
                            && Pedido.PENDIENTE.equals(pedido.getEstado())) {
                        detalleDAO.eliminarPorPedido(idEliminar);
                        pedidoDAO.eliminar(idEliminar);
                    }
                    response.sendRedirect(request.getContextPath() + "/pedidos");
                    break;
                }

                case "detalle": {
                    int idPedido = Integer.parseInt(request.getParameter("id"));
                    Pedido pedido = pedidoDAO.buscarPorId(idPedido);
                    boolean puedeVer = pedido != null
                            && (usuarioSesion.isAdmin() || pedido.getIdUsuario() == usuarioSesion.getIdUsuario());
                    if (!puedeVer) {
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

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        Usuario usuarioSesion = usuarioEnSesion(request);
        if (usuarioSesion == null) {
            response.sendRedirect(request.getContextPath() + "/vistas/login.jsp");
            return;
        }

        String accion = request.getParameter("accion");

        // Avanzar el estado de un pedido es exclusivo del Admin.
        if ("actualizarEstado".equals(accion) && usuarioSesion.isAdmin()) {
            try {
                int idPedido = Integer.parseInt(request.getParameter("id"));
                String nuevoEstado = request.getParameter("nuevoEstado");
                Pedido pedido = pedidoDAO.buscarPorId(idPedido);

                if (pedido != null && esTransicionValida(pedido.getEstado(), nuevoEstado)) {
                    pedidoDAO.actualizarEstado(idPedido, nuevoEstado);
                } else {
                    request.setAttribute("error", "No se pudo actualizar el estado del pedido.");
                }
            } catch (NumberFormatException e) {
                request.setAttribute("error", "Id invalido.");
            } catch (SQLException e) {
                request.setAttribute("error", "Error al actualizar el estado: " + e.getMessage());
            }
        }

        response.sendRedirect(request.getContextPath() + "/pedidos");
    }

    /*
       El estado solo avanza de a un paso, en orden: PENDIENTE ->
       PROCESANDO -> ENTREGADO. No se permite saltar pasos ni retroceder.
     */
    private boolean esTransicionValida(String estadoActual, String nuevoEstado) {
        if (nuevoEstado == null) {
            return false;
        }
        return (Pedido.PENDIENTE.equals(estadoActual) && Pedido.PROCESANDO.equals(nuevoEstado))
                || (Pedido.PROCESANDO.equals(estadoActual) && Pedido.ENTREGADO.equals(nuevoEstado));
    }

    private void listar(HttpServletRequest request, HttpServletResponse response, Usuario usuarioSesion)
            throws ServletException, IOException {
        try {
            if (usuarioSesion.isAdmin()) {
                request.setAttribute("pedidos", pedidoDAO.listarTodos());
            } else {
                request.setAttribute("pedidos", pedidoDAO.listarPorUsuario(usuarioSesion.getIdUsuario()));
            }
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