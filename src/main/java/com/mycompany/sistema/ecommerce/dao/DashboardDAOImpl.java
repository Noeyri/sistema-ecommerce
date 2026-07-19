package com.mycompany.sistema.ecommerce.dao;

import com.mycompany.sistema.ecommerce.conexion.ConexionPostgres;
import com.mycompany.sistema.ecommerce.modelo.ProductoSinVenta;
import com.mycompany.sistema.ecommerce.modelo.ProductoTendencia;
import com.mycompany.sistema.ecommerce.modelo.ResumenVentas;
import com.mycompany.sistema.ecommerce.modelo.VentaCategoria;
import com.mycompany.sistema.ecommerce.modelo.VentaPeriodo;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class DashboardDAOImpl implements DashboardDAO {

    @Override
    public List<VentaPeriodo> ventasPorPeriodo(String periodo) throws SQLException {
        String unidad;
        String formato;
        int limite;
        switch (periodo == null ? "mes" : periodo) {
            case "semana":
                unidad = "week";
                formato = "IYYY-\"Sem\"IW";
                limite = 12;
                break;
            case "anio":
                unidad = "year";
                formato = "YYYY";
                limite = 6;
                break;
            case "mes":
            default:
                unidad = "month";
                formato = "YYYY-MM";
                limite = 12;
                break;
        }

        String sql = "SELECT etiqueta, cantidad_pedidos, ingresos FROM ( "
                + "  SELECT to_char(date_trunc(?, p.fecha_pedido), ?) AS etiqueta, "
                + "         COUNT(DISTINCT p.id_pedido) AS cantidad_pedidos, "
                + "         COALESCE(SUM(p.total), 0) AS ingresos, "
                + "         date_trunc(?, p.fecha_pedido) AS periodo_orden "
                + "  FROM pedidos p "
                + "  GROUP BY etiqueta, periodo_orden "
                + "  ORDER BY periodo_orden DESC "
                + "  LIMIT ? "
                + ") sub "
                + "ORDER BY periodo_orden ASC";

        List<VentaPeriodo> resultado = new ArrayList<>();
        try (Connection con = ConexionPostgres.obtenerConexion();
                PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, unidad);
            ps.setString(2, formato);
            ps.setString(3, unidad);
            ps.setInt(4, limite);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    resultado.add(new VentaPeriodo(
                            rs.getString("etiqueta"),
                            rs.getInt("cantidad_pedidos"),
                            rs.getBigDecimal("ingresos")));
                }
            }
        }
        return resultado;
    }

    @Override
    public List<VentaCategoria> ventasPorCategoria() throws SQLException {
        String sql = "SELECT COALESCE(pr.categoria, 'Sin categoria') AS categoria, "
                + "       COALESCE(SUM(d.cantidad), 0) AS unidades, "
                + "       COALESCE(SUM(d.subtotal), 0) AS ingresos "
                + "FROM productos pr "
                + "LEFT JOIN detalle_pedido d ON d.id_producto = pr.id_producto "
                + "GROUP BY categoria "
                + "ORDER BY ingresos DESC";

        List<VentaCategoria> resultado = new ArrayList<>();
        try (Connection con = ConexionPostgres.obtenerConexion();
                PreparedStatement ps = con.prepareStatement(sql);
                ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                resultado.add(new VentaCategoria(
                        rs.getString("categoria"),
                        rs.getInt("unidades"),
                        rs.getBigDecimal("ingresos")));
            }
        }
        return resultado;
    }

    @Override
    public List<ProductoTendencia> tendenciaMasVendidos(int limite) throws SQLException {
        String sql = "SELECT pr.codigo, pr.nombre, COALESCE(pr.categoria, 'Sin categoria') AS categoria, "
                + "       COALESCE(SUM(d.cantidad), 0) AS unidades, "
                + "       COALESCE(SUM(d.subtotal), 0) AS ingresos "
                + "FROM productos pr "
                + "LEFT JOIN detalle_pedido d ON d.id_producto = pr.id_producto "
                + "GROUP BY pr.id_producto, pr.codigo, pr.nombre, pr.categoria "
                + "HAVING COALESCE(SUM(d.cantidad), 0) > 0 "
                + "ORDER BY unidades DESC "
                + "LIMIT ?";

        List<ProductoTendencia> resultado = new ArrayList<>();
        try (Connection con = ConexionPostgres.obtenerConexion();
                PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, limite);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    resultado.add(new ProductoTendencia(
                            rs.getString("codigo"),
                            rs.getString("nombre"),
                            rs.getString("categoria"),
                            rs.getInt("unidades"),
                            rs.getBigDecimal("ingresos")));
                }
            }
        }
        return resultado;
    }

    @Override
    public List<ProductoSinVenta> productosSinVentas() throws SQLException {
        String sql = "SELECT pr.codigo, pr.nombre, COALESCE(pr.categoria, 'Sin categoria') AS categoria, pr.stock "
                + "FROM productos pr "
                + "LEFT JOIN detalle_pedido d ON d.id_producto = pr.id_producto "
                + "GROUP BY pr.id_producto, pr.codigo, pr.nombre, pr.categoria, pr.stock "
                + "HAVING COALESCE(SUM(d.cantidad), 0) = 0 "
                + "ORDER BY pr.nombre";

        List<ProductoSinVenta> resultado = new ArrayList<>();
        try (Connection con = ConexionPostgres.obtenerConexion();
                PreparedStatement ps = con.prepareStatement(sql);
                ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                resultado.add(new ProductoSinVenta(
                        rs.getString("codigo"),
                        rs.getString("nombre"),
                        rs.getString("categoria"),
                        rs.getInt("stock")));
            }
        }
        return resultado;
    }

    @Override
    public ResumenVentas resumenGeneral() throws SQLException {
        String sqlPedidos = "SELECT COUNT(*) AS total_pedidos, COALESCE(SUM(total), 0) AS total_ingresos FROM pedidos";
        String sqlUnidades = "SELECT COALESCE(SUM(cantidad), 0) AS total_unidades FROM detalle_pedido";
        String sqlSinVentas = "SELECT COUNT(*) AS total FROM ( "
                + "  SELECT pr.id_producto "
                + "  FROM productos pr "
                + "  LEFT JOIN detalle_pedido d ON d.id_producto = pr.id_producto "
                + "  GROUP BY pr.id_producto "
                + "  HAVING COALESCE(SUM(d.cantidad), 0) = 0 "
                + ") sub";

        int totalPedidos = 0;
        BigDecimal totalIngresos = BigDecimal.ZERO;
        int totalUnidades = 0;
        int productosSinVentas = 0;

        try (Connection con = ConexionPostgres.obtenerConexion()) {
            try (PreparedStatement ps = con.prepareStatement(sqlPedidos);
                    ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    totalPedidos = rs.getInt("total_pedidos");
                    totalIngresos = rs.getBigDecimal("total_ingresos");
                }
            }
            try (PreparedStatement ps = con.prepareStatement(sqlUnidades);
                    ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    totalUnidades = rs.getInt("total_unidades");
                }
            }
            try (PreparedStatement ps = con.prepareStatement(sqlSinVentas);
                    ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    productosSinVentas = rs.getInt("total");
                }
            }
        }

        BigDecimal ticketPromedio = totalPedidos > 0
                ? totalIngresos.divide(BigDecimal.valueOf(totalPedidos), 2, java.math.RoundingMode.HALF_UP)
                : BigDecimal.ZERO;

        return new ResumenVentas(totalPedidos, totalIngresos, totalUnidades, ticketPromedio, productosSinVentas);
    }
}