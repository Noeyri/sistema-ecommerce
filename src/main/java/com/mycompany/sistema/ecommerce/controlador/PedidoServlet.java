package com.mycompany.sistema.ecommerce.controlador;

import com.mycompany.sistema.ecommerce.dao.DetallePedidoDAO;
import com.mycompany.sistema.ecommerce.dao.DetallePedidoDAOImpl;
import com.mycompany.sistema.ecommerce.dao.PedidoDAO;
import com.mycompany.sistema.ecommerce.dao.PedidoDAOImpl;
import com.mycompany.sistema.ecommerce.dao.ProductoDAO;
import com.mycompany.sistema.ecommerce.dao.ProductoDAOImpl;
import com.mycompany.sistema.ecommerce.modelo.Cliente;
import com.mycompany.sistema.ecommerce.modelo.DetallePedido;
import com.mycompany.sistema.ecommerce.modelo.Pedido;
import com.mycompany.sistema.ecommerce.modelo.Producto;
import jakarta.servlet.RequestDispatcher;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.time.LocalDate;

/*
 * Gestion de pedidos y su detalle (tablas PostgreSQL "pedidos" y
 * "detalle_pedido"), con descuento de stock en "productos".
 *
 * Rutas:
 *   GET  /pedidos                    -> lista pedidos del cliente en sesion
 *   GET  /pedidos?accion=nuevo       -> formulario para crear pedido (incluye lista de productos)
 *   POST /pedidos?accion=guardar     -> crea el pedido con su detalle
 *   GET  /pedidos?accion=eliminar&id=.. -> elimina un pedido
 *
 * El formulario de creacion (crearPedido.jsp) debe enviar arreglos
 * paralelos "idProducto" y "cantidad" (uno por cada linea del pedido),
 * por ejemplo con checkboxes/inputs repetidos por cada producto listado.
 *
 */
@WebServlet(name = "PedidoServlet", urlPatterns = {"/pedidos"})
public class PedidoServlet extends HttpServlet {

    private final PedidoDAO pedidoDAO = new PedidoDAOImpl();
    private final DetallePedidoDAO detalleDAO = new DetallePedidoDAOImpl();
    private final ProductoDAO productoDAO = new ProductoDAOImpl();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String accion = request.getParameter("accion");
        if (accion == null) {
            accion = "listar";
        }

        try {
            switch (accion) {
                case "nuevo":
                    request.setAttribute("productos", productoDAO.listarTodos());
                    request.getRequestDispatcher("/vistas/pedido/crearPedido.jsp")
                            .forward(request, response);
                    break;

                case "eliminar":
                    int idEliminar = Integer.parseInt(request.getParameter("id"));
                    detalleDAO.eliminarPorPedido(idEliminar);
                    pedidoDAO.eliminar(idEliminar);
                    response.sendRedirect(request.getContextPath() + "/pedidos");
                    break;

                case "detalle":
                    int idPedido = Integer.parseInt(request.getParameter("id"));
                    Pedido pedido = pedidoDAO.buscarPorId(idPedido);
                    if (pedido != null) {
                        pedido.setDetalles(detalleDAO.listarPorPedido(idPedido));
                    }
                    request.setAttribute("pedido", pedido);
                    request.getRequestDispatcher("/vistas/pedido/listaPedidos.jsp")
                            .forward(request, response);
                    break;

                case "listar":
                default:
                    listar(request, response);
                    break;
            }
        } catch (SQLException e) {
            request.setAttribute("error", "Error de base de datos: " + e.getMessage());
            listar(request, response);
        } catch (NumberFormatException e) {
            request.setAttribute("error", "Id invalido.");
            listar(request, response);
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession(false);
        Cliente clienteSesion = (session != null) ? (Cliente) session.getAttribute("cliente") : null;

        if (clienteSesion == null) {
            response.sendRedirect(request.getContextPath() + "/vistas/login.jsp");
            return;
        }

        String[] idsProducto = request.getParameterValues("idProducto");
        String[] cantidades = request.getParameterValues("cantidad");

        if (idsProducto == null || cantidades == null || idsProducto.length == 0
                || idsProducto.length != cantidades.length) {
            request.setAttribute("error", "Debes seleccionar al menos un producto con cantidad valida.");
            request.setAttribute("productos", listarProductosSilencioso(request));
            request.getRequestDispatcher("/vistas/pedido/crearPedido.jsp")
                    .forward(request, response);
            return;
        }

        try {
            BigDecimal total = BigDecimal.ZERO;

            Pedido pedido = new Pedido(clienteSesion.getIdCliente(), LocalDate.now(), BigDecimal.ZERO);
            pedidoDAO.insertar(pedido);

            for (int i = 0; i < idsProducto.length; i++) {
                if (idsProducto[i].isBlank() || cantidades[i].isBlank()) {
                    continue;
                }
                int idProducto = Integer.parseInt(idsProducto[i]);
                int cantidad = Integer.parseInt(cantidades[i]);
                if (cantidad <= 0) {
                    continue;
                }

                Producto producto = productoDAO.buscarPorId(idProducto);
                if (producto == null) {
                    continue;
                }

                BigDecimal subtotal = producto.getPrecio().multiply(BigDecimal.valueOf(cantidad));

                productoDAO.descontarStock(idProducto, cantidad);

                DetallePedido detalle = new DetallePedido(pedido.getIdPedido(), idProducto, cantidad, subtotal);
                detalleDAO.insertar(detalle);

                total = total.add(subtotal);
            }

            if (total.compareTo(BigDecimal.ZERO) == 0) {
                // No se agrego ninguna linea valida: se revierte el pedido vacio
                pedidoDAO.eliminar(pedido.getIdPedido());
                request.setAttribute("error", "El pedido no tiene productos validos.");
                request.setAttribute("productos", listarProductosSilencioso(request));
                request.getRequestDispatcher("/vistas/pedido/crearPedido.jsp")
                        .forward(request, response);
                return;
            }

            pedido.setTotal(total);
            actualizarTotalPedido(pedido);

            response.sendRedirect(request.getContextPath() + "/pedidos");

        } catch (NumberFormatException e) {
            request.setAttribute("error", "Cantidad o producto invalido.");
            request.setAttribute("productos", listarProductosSilencioso(request));
            request.getRequestDispatcher("/vistas/pedido/crearPedido.jsp")
                    .forward(request, response);
        } catch (SQLException e) {
            request.setAttribute("error", "Error al registrar el pedido: " + e.getMessage());
            request.setAttribute("productos", listarProductosSilencioso(request));
            request.getRequestDispatcher("/vistas/pedido/crearPedido.jsp")
                    .forward(request, response);
        }
    }

    /**
     * PedidoDAO no expone un metodo de actualizar total directamente
     * (solo insertar/eliminar), asi que se hace un update puntual aqui.
     * Si se prefiere, este metodo se puede mover a PedidoDAO/PedidoDAOImpl
     * como un metodo actualizarTotal(Pedido).
     */
    private void actualizarTotalPedido(Pedido pedido) throws SQLException {
        try (var con = com.mycompany.sistema.ecommerce.conexion.ConexionPostgres.obtenerConexion();
                var ps = con.prepareStatement("UPDATE pedidos SET total = ? WHERE id_pedido = ?")) {
            ps.setBigDecimal(1, pedido.getTotal());
            ps.setInt(2, pedido.getIdPedido());
            ps.executeUpdate();
        }
    }

    private void listar(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        try {
            HttpSession session = request.getSession(false);
            Cliente clienteSesion = (session != null) ? (Cliente) session.getAttribute("cliente") : null;

            if (clienteSesion != null) {
                request.setAttribute("pedidos", pedidoDAO.listarPorCliente(clienteSesion.getIdCliente()));
            } else {
                request.setAttribute("pedidos", pedidoDAO.listarTodos());
            }
        } catch (SQLException e) {
            request.setAttribute("error", "Error al listar pedidos: " + e.getMessage());
        }
        RequestDispatcher rd = request.getRequestDispatcher("/vistas/pedido/listaPedidos.jsp");
        rd.forward(request, response);
    }

    private java.util.List<Producto> listarProductosSilencioso(HttpServletRequest request) {
        try {
            return productoDAO.listarTodos();
        } catch (SQLException e) {
            return java.util.Collections.emptyList();
        }
    }
}