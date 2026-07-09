package com.mycompany.sistema.ecommerce.controlador;

import com.mycompany.sistema.ecommerce.dao.DetallePedidoDAO;
import com.mycompany.sistema.ecommerce.dao.DetallePedidoDAOImpl;
import com.mycompany.sistema.ecommerce.dao.PedidoDAO;
import com.mycompany.sistema.ecommerce.dao.PedidoDAOImpl;
import com.mycompany.sistema.ecommerce.dao.ProductoDAO;
import com.mycompany.sistema.ecommerce.dao.ProductoDAOImpl;
import com.mycompany.sistema.ecommerce.modelo.DetallePedido;
import com.mycompany.sistema.ecommerce.modelo.ItemCarrito;
import com.mycompany.sistema.ecommerce.modelo.Pedido;
import com.mycompany.sistema.ecommerce.modelo.Producto;
import com.mycompany.sistema.ecommerce.modelo.Usuario;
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
import java.util.LinkedHashMap;
import java.util.Map;

/*
 * Carrito de compras del Cliente. El carrito vive en la sesion HTTP
 * (mapa idProducto -> ItemCarrito) hasta que se confirma, momento en el
 * que se transforma en un Pedido con su DetallePedido en PostgreSQL,
 * descontando stock (misma logica que antes tenia PedidoServlet al crear
 * un pedido).
 *
 * Protegido por RolFilter: solo un Cliente (no Admin) puede llegar aca.
 *
 * Rutas:
 *   GET  /carrito                       -> ver contenido del carrito
 *   POST /carrito?accion=agregar        -> agrega un producto (idProducto, cantidad)
 *   POST /carrito?accion=actualizar     -> actualiza la cantidad de una linea (idProducto, cantidad)
 *   POST /carrito?accion=eliminar       -> quita una linea (idProducto)
 *   POST /carrito?accion=confirmar      -> confirma el pedido con lo que haya en el carrito
 */
@WebServlet(name = "CarritoServlet", urlPatterns = {"/carrito"})
public class CarritoServlet extends HttpServlet {

    private static final String SESSION_CARRITO = "carrito";

    private final ProductoDAO productoDAO = new ProductoDAOImpl();
    private final PedidoDAO pedidoDAO = new PedidoDAOImpl();
    private final DetallePedidoDAO detalleDAO = new DetallePedidoDAOImpl();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        mostrarCarrito(request, response, null);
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
        if (accion == null) {
            accion = "agregar";
        }

        try {
            switch (accion) {
                case "agregar":
                    agregar(request);
                    break;
                case "actualizar":
                    actualizar(request);
                    break;
                case "eliminar":
                    eliminar(request);
                    break;
                case "confirmar":
                    confirmar(request, response, usuarioSesion);
                    return; // ya redirige u olvida a listaPedidos
                default:
                    break;
            }
        } catch (NumberFormatException e) {
            mostrarCarrito(request, response, "Cantidad o producto invalido.");
            return;
        } catch (SQLException e) {
            mostrarCarrito(request, response, "Error de base de datos: " + e.getMessage());
            return;
        }

        response.sendRedirect(request.getContextPath() + "/carrito");
    }

    private void agregar(HttpServletRequest request) throws SQLException {
        int idProducto = Integer.parseInt(request.getParameter("idProducto"));
        int cantidad = Integer.parseInt(request.getParameter("cantidad"));
        if (cantidad <= 0) {
            return;
        }

        Producto producto = productoDAO.buscarPorId(idProducto);
        if (producto == null) {
            return;
        }

        Map<Integer, ItemCarrito> carrito = obtenerCarrito(request);
        ItemCarrito item = carrito.get(idProducto);
        int nuevaCantidad = (item != null ? item.getCantidad() : 0) + cantidad;
        nuevaCantidad = Math.min(nuevaCantidad, producto.getStock());
        if (nuevaCantidad <= 0) {
            return;
        }

        carrito.put(idProducto, new ItemCarrito(idProducto, producto.getNombre(), producto.getPrecio(), nuevaCantidad));
    }

    private void actualizar(HttpServletRequest request) throws SQLException {
        int idProducto = Integer.parseInt(request.getParameter("idProducto"));
        int cantidad = Integer.parseInt(request.getParameter("cantidad"));

        Map<Integer, ItemCarrito> carrito = obtenerCarrito(request);
        if (cantidad <= 0) {
            carrito.remove(idProducto);
            return;
        }

        Producto producto = productoDAO.buscarPorId(idProducto);
        if (producto == null) {
            carrito.remove(idProducto);
            return;
        }

        cantidad = Math.min(cantidad, producto.getStock());
        carrito.put(idProducto, new ItemCarrito(idProducto, producto.getNombre(), producto.getPrecio(), cantidad));
    }

    private void eliminar(HttpServletRequest request) {
        int idProducto = Integer.parseInt(request.getParameter("idProducto"));
        obtenerCarrito(request).remove(idProducto);
    }

    private void confirmar(HttpServletRequest request, HttpServletResponse response, Usuario usuarioSesion)
            throws IOException, ServletException {

        Map<Integer, ItemCarrito> carrito = obtenerCarrito(request);
        if (carrito.isEmpty()) {
            mostrarCarrito(request, response, "El carrito esta vacio.");
            return;
        }

        try {
            BigDecimal total = BigDecimal.ZERO;
            Pedido pedido = new Pedido(usuarioSesion.getIdUsuario(), LocalDate.now(), BigDecimal.ZERO);
            pedidoDAO.insertar(pedido);

            for (ItemCarrito item : carrito.values()) {
                productoDAO.descontarStock(item.getIdProducto(), item.getCantidad());

                DetallePedido detalle = new DetallePedido(
                        pedido.getIdPedido(), item.getIdProducto(), item.getCantidad(), item.getSubtotal());
                detalleDAO.insertar(detalle);

                total = total.add(item.getSubtotal());
            }

            pedido.setTotal(total);
            actualizarTotalPedido(pedido);

            carrito.clear();
            response.sendRedirect(request.getContextPath() + "/pedidos");

        } catch (SQLException e) {
            mostrarCarrito(request, response, "Error al confirmar el pedido: " + e.getMessage());
        }
    }

    private void actualizarTotalPedido(Pedido pedido) throws SQLException {
        try (var con = com.mycompany.sistema.ecommerce.conexion.ConexionPostgres.obtenerConexion();
                var ps = con.prepareStatement("UPDATE pedidos SET total = ? WHERE id_pedido = ?")) {
            ps.setBigDecimal(1, pedido.getTotal());
            ps.setInt(2, pedido.getIdPedido());
            ps.executeUpdate();
        }
    }

    private void mostrarCarrito(HttpServletRequest request, HttpServletResponse response, String error)
            throws ServletException, IOException {
        Map<Integer, ItemCarrito> carrito = obtenerCarrito(request);

        BigDecimal total = BigDecimal.ZERO;
        for (ItemCarrito item : carrito.values()) {
            total = total.add(item.getSubtotal());
        }

        if (error != null) {
            request.setAttribute("error", error);
        }
        request.setAttribute("items", carrito.values());
        request.setAttribute("total", total);
        RequestDispatcher rd = request.getRequestDispatcher("/vistas/carrito/verCarrito.jsp");
        rd.forward(request, response);
    }

    @SuppressWarnings("unchecked")
    private Map<Integer, ItemCarrito> obtenerCarrito(HttpServletRequest request) {
        HttpSession session = request.getSession(true);
        Map<Integer, ItemCarrito> carrito = (Map<Integer, ItemCarrito>) session.getAttribute(SESSION_CARRITO);
        if (carrito == null) {
            carrito = new LinkedHashMap<>();
            session.setAttribute(SESSION_CARRITO, carrito);
        }
        return carrito;
    }

    private Usuario usuarioEnSesion(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        return (session != null) ? (Usuario) session.getAttribute("usuario") : null;
    }
}
