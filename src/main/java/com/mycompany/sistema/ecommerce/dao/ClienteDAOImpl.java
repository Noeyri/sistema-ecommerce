package com.mycompany.sistema.ecommerce.dao;

import com.mycompany.sistema.ecommerce.conexion.ConexionPostgres;
import com.mycompany.sistema.ecommerce.modelo.Cliente;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import org.mindrot.jbcrypt.BCrypt;

public class ClienteDAOImpl implements ClienteDAO {

    @Override
    public Cliente buscarPorId(int idCliente) throws SQLException {
        String sql = "SELECT id_cliente, nombre, email, telefono, fecha_registro "
                + "FROM clientes WHERE id_cliente = ?";
        try (Connection con = ConexionPostgres.obtenerConexion();
                PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idCliente);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapearCliente(rs);
                }
            }
        }
        return null;
    }

    @Override
    public Cliente buscarPorEmail(String email) throws SQLException {
        // Incluye el password (hash) porque es para autenticar en LoginServlet
        String sql = "SELECT id_cliente, nombre, email, telefono, password, fecha_registro "
                + "FROM clientes WHERE email = ?";
        try (Connection con = ConexionPostgres.obtenerConexion();
                PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, email);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    Cliente c = mapearCliente(rs);
                    c.setPassword(rs.getString("password"));
                    return c;
                }
            }
        }
        return null;
    }

    @Override
    public List<Cliente> listarTodos() throws SQLException {
        String sql = "SELECT id_cliente, nombre, email, telefono, fecha_registro "
                + "FROM clientes ORDER BY nombre";
        List<Cliente> clientes = new ArrayList<>();
        try (Connection con = ConexionPostgres.obtenerConexion();
                PreparedStatement ps = con.prepareStatement(sql);
                ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                clientes.add(mapearCliente(rs));
            }
        }
        return clientes;
    }

    @Override
    public void insertar(Cliente cliente) throws SQLException {
        // cliente.getPassword() debe venir en texto plano desde el servlet;
        // aqui se hashea antes de guardar, nunca se persiste en texto plano.
        String hash = BCrypt.hashpw(cliente.getPassword(), BCrypt.gensalt());

        String sql = "INSERT INTO clientes (nombre, email, telefono, password, fecha_registro) "
                + "VALUES (?, ?, ?, ?, ?)";
        try (Connection con = ConexionPostgres.obtenerConexion();
                PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, cliente.getNombre());
            ps.setString(2, cliente.getEmail());
            ps.setString(3, cliente.getTelefono());
            ps.setString(4, hash);
            ps.setObject(5, cliente.getFechaRegistro());
            ps.executeUpdate();

            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    cliente.setIdCliente(rs.getInt(1));
                }
            }
            // Se limpia el password en memoria del objeto (ya no se necesita en texto plano)
            cliente.setPassword(null);
        }
    }

    @Override
    public void actualizar(Cliente cliente) throws SQLException {
        String sql = "UPDATE clientes SET nombre = ?, email = ?, telefono = ? "
                + "WHERE id_cliente = ?";
        try (Connection con = ConexionPostgres.obtenerConexion();
                PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, cliente.getNombre());
            ps.setString(2, cliente.getEmail());
            ps.setString(3, cliente.getTelefono());
            ps.setInt(4, cliente.getIdCliente());
            ps.executeUpdate();
        }
    }

    /**
     * Cambia la contraseña de un cliente. No forma parte de la interfaz
     * ClienteDAO porque no es parte del CRUD estandar; se expone aca por
     * si LoginServlet/ClienteServlet la necesitan directamente.
     */
    public void cambiarPassword(int idCliente, String passwordNuevoPlano) throws SQLException {
        String hash = BCrypt.hashpw(passwordNuevoPlano, BCrypt.gensalt());
        String sql = "UPDATE clientes SET password = ? WHERE id_cliente = ?";
        try (Connection con = ConexionPostgres.obtenerConexion();
                PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, hash);
            ps.setInt(2, idCliente);
            ps.executeUpdate();
        }
    }

    @Override
    public void eliminar(int idCliente) throws SQLException {
        String sql = "DELETE FROM clientes WHERE id_cliente = ?";
        try (Connection con = ConexionPostgres.obtenerConexion();
                PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idCliente);
            ps.executeUpdate();
        }
    }

    private Cliente mapearCliente(ResultSet rs) throws SQLException {
        Cliente c = new Cliente();
        c.setIdCliente(rs.getInt("id_cliente"));
        c.setNombre(rs.getString("nombre"));
        c.setEmail(rs.getString("email"));
        c.setTelefono(rs.getString("telefono"));
        c.setFechaRegistro(rs.getObject("fecha_registro", java.time.LocalDate.class));
        return c;
    }
}