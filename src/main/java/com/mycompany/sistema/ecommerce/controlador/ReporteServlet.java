package com.mycompany.sistema.ecommerce.controlador;

import com.mycompany.sistema.ecommerce.dao.DetallePedidoDAO;
import com.mycompany.sistema.ecommerce.dao.DetallePedidoDAOImpl;
import com.mycompany.sistema.ecommerce.util.Reportes;
import jakarta.servlet.RequestDispatcher;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.SQLException;

/*
 * Modulo de Consultas y Reportes: la unica pantalla que integra en una
 * sola vista datos de PostgreSQL (usuarios, pedidos, productos vendidos)
 * y de MongoDB (comentarios, preferencias), usando id_usuario como llave
 * comun. Es de solo lectura.
 *
 * Protegido por RolFilter: solo Admin puede acceder (mismo criterio que
 * /usuarios).
 *
 * Ruta:
 *   GET /reportes -> muestra ambos reportes (clientes y productos)
 */
@WebServlet(name = "ReporteServlet", urlPatterns = {"/reportes"})
public class ReporteServlet extends HttpServlet {

    private final DetallePedidoDAO detalleDAO = new DetallePedidoDAOImpl();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        try {
            request.setAttribute("reporteClientes", Reportes.reporteClientes());
            request.setAttribute("reporteProductos", detalleDAO.unidadesVendidasPorProducto());
        } catch (SQLException e) {
            request.setAttribute("error", "Error al generar los reportes: " + e.getMessage());
        }

        RequestDispatcher rd = request.getRequestDispatcher("/vistas/reporte/reportes.jsp");
        rd.forward(request, response);
    }
}
