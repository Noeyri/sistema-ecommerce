package com.mycompany.sistema.ecommerce.dao;

import com.mycompany.sistema.ecommerce.conexion.ConexionPostgres;
import com.mycompany.sistema.ecommerce.modelo.Producto;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class ProductoDAOImpl implements ProductoDAO {

    private static final String COLUMNAS =
            "id_producto, codigo, nombre, categoria, marca, modelo, precio, stock";

    @Override
    public Producto buscarPorId(int idProducto) throws SQLException {
        String sql = "SELECT " + COLUMNAS + " FROM productos WHERE id_producto = ?";
        try (Connection con = ConexionPostgres.obtenerConexion();
                PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idProducto);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapearProducto(rs);
                }
            }
        }
        return null;
    }

    @Override
    public List<Producto> listarTodos() throws SQLException {
        String sql = "SELECT " + COLUMNAS + " FROM productos ORDER BY nombre";
        List<Producto> productos = new ArrayList<>();
        try (Connection con = ConexionPostgres.obtenerConexion();
                PreparedStatement ps = con.prepareStatement(sql);
                ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                productos.add(mapearProducto(rs));
            }
        }
        return productos;
    }

    @Override
    public void insertar(Producto producto) throws SQLException {
        String sql = "INSERT INTO productos (codigo, nombre, categoria, marca, modelo, precio, stock) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (Connection con = ConexionPostgres.obtenerConexion();
                PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, producto.getCodigo());
            ps.setString(2, producto.getNombre());
            ps.setString(3, producto.getCategoria());
            ps.setString(4, producto.getMarca());
            ps.setString(5, producto.getModelo());
            ps.setBigDecimal(6, producto.getPrecio());
            ps.setInt(7, producto.getStock());
            ps.executeUpdate();

            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    producto.setIdProducto(rs.getInt(1));
                }
            }
        }
    }

    @Override
    public void actualizar(Producto producto) throws SQLException {
        String sql = "UPDATE productos SET codigo = ?, nombre = ?, categoria = ?, marca = ?, "
                + "modelo = ?, precio = ?, stock = ? WHERE id_producto = ?";
        try (Connection con = ConexionPostgres.obtenerConexion();
                PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, producto.getCodigo());
            ps.setString(2, producto.getNombre());
            ps.setString(3, producto.getCategoria());
            ps.setString(4, producto.getMarca());
            ps.setString(5, producto.getModelo());
            ps.setBigDecimal(6, producto.getPrecio());
            ps.setInt(7, producto.getStock());
            ps.setInt(8, producto.getIdProducto());
            ps.executeUpdate();
        }
    }

    @Override
    public void eliminar(int idProducto) throws SQLException {
        String sql = "DELETE FROM productos WHERE id_producto = ?";
        try (Connection con = ConexionPostgres.obtenerConexion();
                PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idProducto);
            ps.executeUpdate();
        }
    }

    @Override
    public void descontarStock(int idProducto, int cantidad) throws SQLException {
        String sql = "UPDATE productos SET stock = stock - ? WHERE id_producto = ? AND stock >= ?";
        try (Connection con = ConexionPostgres.obtenerConexion();
                PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, cantidad);
            ps.setInt(2, idProducto);
            ps.setInt(3, cantidad);
            int filas = ps.executeUpdate();
            if (filas == 0) {
                throw new SQLException("Stock insuficiente para el producto id=" + idProducto);
            }
        }
    }

    private Producto mapearProducto(ResultSet rs) throws SQLException {
        Producto p = new Producto();
        p.setIdProducto(rs.getInt("id_producto"));
        p.setCodigo(rs.getString("codigo"));
        p.setNombre(rs.getString("nombre"));
        p.setCategoria(rs.getString("categoria"));
        p.setMarca(rs.getString("marca"));
        p.setModelo(rs.getString("modelo"));
        p.setPrecio(rs.getBigDecimal("precio"));
        p.setStock(rs.getInt("stock"));
        return p;
    }
}