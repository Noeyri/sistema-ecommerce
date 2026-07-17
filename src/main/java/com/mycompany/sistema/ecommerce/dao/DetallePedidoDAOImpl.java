package com.mycompany.sistema.ecommerce.dao;

import com.mycompany.sistema.ecommerce.conexion.ConexionPostgres;
import com.mycompany.sistema.ecommerce.modelo.DetallePedido;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class DetallePedidoDAOImpl implements DetallePedidoDAO {

    private static final String SELECT_BASE =
            "SELECT d.id_detalle, d.id_pedido, d.id_producto, d.cantidad, d.subtotal, pr.nombre AS nombre_producto "
            + "FROM detalle_pedido d JOIN productos pr ON d.id_producto = pr.id_producto ";

    @Override
    public List<DetallePedido> listarPorPedido(int idPedido) throws SQLException {
        String sql = SELECT_BASE + "WHERE d.id_pedido = ?";
        List<DetallePedido> detalles = new ArrayList<>();
        try (Connection con = ConexionPostgres.obtenerConexion();
                PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idPedido);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    detalles.add(mapearDetalle(rs));
                }
            }
        }
        return detalles;
    }

    @Override
    public void insertar(DetallePedido detalle) throws SQLException {
        String sql = "INSERT INTO detalle_pedido (id_pedido, id_producto, cantidad, subtotal) "
                + "VALUES (?, ?, ?, ?)";
        try (Connection con = ConexionPostgres.obtenerConexion();
                PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, detalle.getIdPedido());
            ps.setInt(2, detalle.getIdProducto());
            ps.setInt(3, detalle.getCantidad());
            ps.setBigDecimal(4, detalle.getSubtotal());
            ps.executeUpdate();

            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    detalle.setIdDetalle(rs.getInt(1));
                }
            }
        }
    }

    @Override
    public void eliminarPorPedido(int idPedido) throws SQLException {
        String sql = "DELETE FROM detalle_pedido WHERE id_pedido = ?";
        try (Connection con = ConexionPostgres.obtenerConexion();
                PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idPedido);
            ps.executeUpdate();
        }
    }

    // Consultas del reporte unificado de "Productos" (LEFT JOIN desde
    // productos para incluir tambien los que aun no se vendieron). Se
    // exponen como constantes publicas para que ExportServlet pueda
    // reutilizar el MISMO texto en el archivo .sql exportado, sin
    // duplicar la consulta y arriesgarse a que queden desincronizadas.
    public static final String SQL_VENTAS_TOTAL =
            "SELECT pr.id_producto, pr.nombre AS nombre_producto, "
            + "COALESCE(SUM(d.cantidad), 0) AS total_cantidad, "
            + "COALESCE(SUM(d.subtotal), 0) AS total_subtotal "
            + "FROM productos pr "
            + "LEFT JOIN detalle_pedido d ON d.id_producto = pr.id_producto "
            + "GROUP BY pr.id_producto, pr.nombre "
            + "ORDER BY pr.nombre";

    public static final String SQL_VENTAS_MAS_VENDIDOS =
            "SELECT pr.id_producto, pr.nombre AS nombre_producto, "
            + "COALESCE(SUM(d.cantidad), 0) AS total_cantidad, "
            + "COALESCE(SUM(d.subtotal), 0) AS total_subtotal "
            + "FROM productos pr "
            + "LEFT JOIN detalle_pedido d ON d.id_producto = pr.id_producto "
            + "GROUP BY pr.id_producto, pr.nombre "
            + "ORDER BY total_cantidad DESC "
            + "LIMIT 3";

    public static final String SQL_VENTAS_MENOS_VENDIDOS =
            "SELECT pr.id_producto, pr.nombre AS nombre_producto, "
            + "COALESCE(SUM(d.cantidad), 0) AS total_cantidad, "
            + "COALESCE(SUM(d.subtotal), 0) AS total_subtotal "
            + "FROM productos pr "
            + "LEFT JOIN detalle_pedido d ON d.id_producto = pr.id_producto "
            + "GROUP BY pr.id_producto, pr.nombre "
            + "ORDER BY total_cantidad ASC "
            + "LIMIT 3";

    @Override
    public List<DetallePedido> ventasPorProducto(String vista) throws SQLException {
        String sql;
        switch (vista == null ? "total" : vista) {
            case "mas":
                sql = SQL_VENTAS_MAS_VENDIDOS;
                break;
            case "menos":
                sql = SQL_VENTAS_MENOS_VENDIDOS;
                break;
            case "total":
            default:
                sql = SQL_VENTAS_TOTAL;
                break;
        }
        List<DetallePedido> resultado = new ArrayList<>();
        try (Connection con = ConexionPostgres.obtenerConexion();
                PreparedStatement ps = con.prepareStatement(sql);
                ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                DetallePedido d = new DetallePedido();
                d.setIdProducto(rs.getInt("id_producto"));
                d.setNombreProducto(rs.getString("nombre_producto"));
                d.setCantidad(rs.getInt("total_cantidad"));
                d.setSubtotal(rs.getBigDecimal("total_subtotal"));
                resultado.add(d);
            }
        }
        return resultado;
    }

    private DetallePedido mapearDetalle(ResultSet rs) throws SQLException {
        DetallePedido d = new DetallePedido();
        d.setIdDetalle(rs.getInt("id_detalle"));
        d.setIdPedido(rs.getInt("id_pedido"));
        d.setIdProducto(rs.getInt("id_producto"));
        d.setCantidad(rs.getInt("cantidad"));
        d.setSubtotal(rs.getBigDecimal("subtotal"));
        d.setNombreProducto(rs.getString("nombre_producto"));
        return d;
    }
}