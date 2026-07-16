package com.mycompany.sistema.ecommerce.dao;

import com.mycompany.sistema.ecommerce.conexion.ConexionPostgres;
import com.mycompany.sistema.ecommerce.modelo.Pedido;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class PedidoDAOImpl implements PedidoDAO {

    private static final String SELECT_BASE =
            "SELECT p.id_pedido, p.id_usuario, p.fecha_pedido, p.total, p.estado, c.nombre AS nombre_usuario "
            + "FROM pedidos p JOIN usuarios c ON p.id_usuario = c.id_usuario ";

    @Override
    public Pedido buscarPorId(int idPedido) throws SQLException {
        String sql = SELECT_BASE + "WHERE p.id_pedido = ?";
        try (Connection con = ConexionPostgres.obtenerConexion();
                PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idPedido);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapearPedido(rs);
                }
            }
        }
        return null;
    }

    @Override
    public List<Pedido> listarPorUsuario(int idUsuario) throws SQLException {
        String sql = SELECT_BASE + "WHERE p.id_usuario = ? ORDER BY p.fecha_pedido DESC";
        List<Pedido> pedidos = new ArrayList<>();
        try (Connection con = ConexionPostgres.obtenerConexion();
                PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idUsuario);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    pedidos.add(mapearPedido(rs));
                }
            }
        }
        return pedidos;
    }

    @Override
    public List<Pedido> listarTodos() throws SQLException {
        String sql = SELECT_BASE + "ORDER BY p.fecha_pedido DESC";
        List<Pedido> pedidos = new ArrayList<>();
        try (Connection con = ConexionPostgres.obtenerConexion();
                PreparedStatement ps = con.prepareStatement(sql);
                ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                pedidos.add(mapearPedido(rs));
            }
        }
        return pedidos;
    }

    @Override
    public void insertar(Pedido pedido) throws SQLException {
        String sql = "INSERT INTO pedidos (id_usuario, fecha_pedido, total) VALUES (?, ?, ?)";
        try (Connection con = ConexionPostgres.obtenerConexion();
                PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, pedido.getIdUsuario());
            ps.setObject(2, pedido.getFechaPedido());
            ps.setBigDecimal(3, pedido.getTotal());
            ps.executeUpdate();

            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    pedido.setIdPedido(rs.getInt(1));
                }
            }
        }
    }

    @Override
    public void eliminar(int idPedido) throws SQLException {
        String sql = "DELETE FROM pedidos WHERE id_pedido = ?";
        try (Connection con = ConexionPostgres.obtenerConexion();
                PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idPedido);
            ps.executeUpdate();
        }
    }

    @Override
    public void actualizarEstado(int idPedido, String estado) throws SQLException {
        String sql = "UPDATE pedidos SET estado = ? WHERE id_pedido = ?";
        try (Connection con = ConexionPostgres.obtenerConexion();
                PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, estado);
            ps.setInt(2, idPedido);
            ps.executeUpdate();
        }
    }

    private Pedido mapearPedido(ResultSet rs) throws SQLException {
        Pedido p = new Pedido();
        p.setIdPedido(rs.getInt("id_pedido"));
        p.setIdUsuario(rs.getInt("id_usuario"));
        p.setFechaPedido(rs.getObject("fecha_pedido", java.time.LocalDate.class));
        p.setTotal(rs.getBigDecimal("total"));
        p.setEstado(rs.getString("estado"));
        p.setNombreUsuario(rs.getString("nombre_usuario"));
        return p;
    }
}