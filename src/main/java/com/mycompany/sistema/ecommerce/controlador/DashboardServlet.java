package com.mycompany.sistema.ecommerce.controlador;

import com.mycompany.sistema.ecommerce.dao.DashboardDAO;
import com.mycompany.sistema.ecommerce.dao.DashboardDAOImpl;
import com.mycompany.sistema.ecommerce.modelo.ProductoSinVenta;
import com.mycompany.sistema.ecommerce.modelo.ProductoTendencia;
import com.mycompany.sistema.ecommerce.modelo.ResumenVentas;
import com.mycompany.sistema.ecommerce.modelo.VentaCategoria;
import com.mycompany.sistema.ecommerce.modelo.VentaPeriodo;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.SQLException;
import org.json.JSONArray;
import org.json.JSONObject;

/*
    Dashboard tipo "Power BI" de Reportes > Productos: entrega en JSON las
    agregaciones que arma DashboardDAO para que el JS de reportes.jsp las
    dibuje con Chart.js (sin recargar la pagina). Protegido por RolFilter
    igual que /reportes (solo Admin).

    GET /reportes/dashboard?tipo=periodo&periodo=semana|mes|anio
        -> { etiquetas: [...], pedidos: [...], ingresos: [...] }
    GET /reportes/dashboard?tipo=categoria
        -> { etiquetas: [...], unidades: [...], ingresos: [...] }
    GET /reportes/dashboard?tipo=tendencia
        -> { etiquetas: [...], unidades: [...], ingresos: [...] }
    GET /reportes/dashboard?tipo=sinventas
        -> { productos: [ {codigo, nombre, categoria, stock}, ... ] }
    GET /reportes/dashboard?tipo=resumen
        -> { totalPedidos, totalIngresos, totalUnidades, ticketPromedio, productosSinVentas }
 */
@WebServlet(name = "DashboardServlet", urlPatterns = {"/reportes/dashboard"})
public class DashboardServlet extends HttpServlet {

    private final DashboardDAO dashboardDAO = new DashboardDAOImpl();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");

        String tipo = request.getParameter("tipo");
        tipo = tipo == null ? "resumen" : tipo;

        JSONObject salida = new JSONObject();
        try {
            switch (tipo) {
                case "periodo":
                    salida = construirVentasPorPeriodo(request.getParameter("periodo"));
                    break;
                case "categoria":
                    salida = construirVentasPorCategoria();
                    break;
                case "tendencia":
                    salida = construirTendencia();
                    break;
                case "sinventas":
                    salida = construirSinVentas();
                    break;
                case "resumen":
                default:
                    salida = construirResumen();
                    break;
            }
        } catch (SQLException e) {
            response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            salida = new JSONObject();
            salida.put("error", "Error de base de datos: " + e.getMessage());
        }

        response.getWriter().write(salida.toString());
    }

    private JSONObject construirVentasPorPeriodo(String periodo) throws SQLException {
        String periodoValido = ("semana".equals(periodo) || "anio".equals(periodo)) ? periodo : "mes";
        JSONArray etiquetas = new JSONArray();
        JSONArray pedidos = new JSONArray();
        JSONArray ingresos = new JSONArray();

        for (VentaPeriodo fila : dashboardDAO.ventasPorPeriodo(periodoValido)) {
            etiquetas.put(fila.getEtiqueta());
            pedidos.put(fila.getCantidadPedidos());
            ingresos.put(fila.getIngresos());
        }

        JSONObject salida = new JSONObject();
        salida.put("periodo", periodoValido);
        salida.put("etiquetas", etiquetas);
        salida.put("pedidos", pedidos);
        salida.put("ingresos", ingresos);
        return salida;
    }

    private JSONObject construirVentasPorCategoria() throws SQLException {
        JSONArray etiquetas = new JSONArray();
        JSONArray unidades = new JSONArray();
        JSONArray ingresos = new JSONArray();

        for (VentaCategoria fila : dashboardDAO.ventasPorCategoria()) {
            etiquetas.put(fila.getCategoria());
            unidades.put(fila.getUnidades());
            ingresos.put(fila.getIngresos());
        }

        JSONObject salida = new JSONObject();
        salida.put("etiquetas", etiquetas);
        salida.put("unidades", unidades);
        salida.put("ingresos", ingresos);
        return salida;
    }

    private JSONObject construirTendencia() throws SQLException {
        JSONArray etiquetas = new JSONArray();
        JSONArray unidades = new JSONArray();
        JSONArray ingresos = new JSONArray();

        for (ProductoTendencia fila : dashboardDAO.tendenciaMasVendidos(5)) {
            etiquetas.put(fila.getCodigo() + " - " + fila.getNombre());
            unidades.put(fila.getUnidades());
            ingresos.put(fila.getIngresos());
        }

        JSONObject salida = new JSONObject();
        salida.put("etiquetas", etiquetas);
        salida.put("unidades", unidades);
        salida.put("ingresos", ingresos);
        return salida;
    }

    private JSONObject construirSinVentas() throws SQLException {
        JSONArray productos = new JSONArray();
        for (ProductoSinVenta p : dashboardDAO.productosSinVentas()) {
            JSONObject obj = new JSONObject();
            obj.put("codigo", p.getCodigo());
            obj.put("nombre", p.getNombre());
            obj.put("categoria", p.getCategoria());
            obj.put("stock", p.getStock());
            productos.put(obj);
        }
        JSONObject salida = new JSONObject();
        salida.put("productos", productos);
        return salida;
    }

    private JSONObject construirResumen() throws SQLException {
        ResumenVentas r = dashboardDAO.resumenGeneral();
        JSONObject salida = new JSONObject();
        salida.put("totalPedidos", r.getTotalPedidos());
        salida.put("totalIngresos", r.getTotalIngresos());
        salida.put("totalUnidades", r.getTotalUnidadesVendidas());
        salida.put("ticketPromedio", r.getTicketPromedio());
        salida.put("productosSinVentas", r.getProductosSinVentas());
        return salida;
    }
}