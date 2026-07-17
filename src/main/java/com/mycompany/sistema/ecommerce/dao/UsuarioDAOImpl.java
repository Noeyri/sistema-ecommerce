package com.mycompany.sistema.ecommerce.dao;

import com.mycompany.sistema.ecommerce.conexion.ConexionPostgres;
import com.mycompany.sistema.ecommerce.modelo.Usuario;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import org.mindrot.jbcrypt.BCrypt;

public class UsuarioDAOImpl implements UsuarioDAO {

    @Override
    public Usuario buscarPorId(int idUsuario) throws SQLException {
        String sql = "SELECT id_usuario, nombre, email, telefono, rol, fecha_registro "
                + "FROM usuarios WHERE id_usuario = ?";
        try (Connection con = ConexionPostgres.obtenerConexion();
                PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idUsuario);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapearUsuario(rs);
                }
            }
        }
        return null;
    }

    @Override
    public Usuario buscarPorEmail(String email) throws SQLException {
        String sql = "SELECT id_usuario, nombre, email, telefono, password, rol, fecha_registro "
                + "FROM usuarios WHERE email = ?";
        try (Connection con = ConexionPostgres.obtenerConexion();
                PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, email);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    Usuario c = mapearUsuario(rs);
                    c.setPassword(rs.getString("password"));
                    return c;
                }
            }
        }
        return null;
    }

    @Override
    public List<Usuario> listarTodos() throws SQLException {
        String sql = "SELECT id_usuario, nombre, email, telefono, rol, fecha_registro "
                + "FROM usuarios ORDER BY nombre";
        List<Usuario> usuarios = new ArrayList<>();
        try (Connection con = ConexionPostgres.obtenerConexion();
                PreparedStatement ps = con.prepareStatement(sql);
                ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                usuarios.add(mapearUsuario(rs));
            }
        }
        return usuarios;
    }

    @Override
    public List<Usuario> listarClientes() throws SQLException {
        // Filtrado por rol en el propio SQL (no se trae a los Admin y se
        // descarta en Java): usado por el reporte de Clientes.
        String sql = "SELECT id_usuario, nombre, email, telefono, rol, fecha_registro "
                + "FROM usuarios WHERE rol = 'Cliente' ORDER BY nombre";
        List<Usuario> usuarios = new ArrayList<>();
        try (Connection con = ConexionPostgres.obtenerConexion();
                PreparedStatement ps = con.prepareStatement(sql);
                ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                usuarios.add(mapearUsuario(rs));
            }
        }
        return usuarios;
    }

    @Override
    public List<Usuario> listarClientesConPassword() throws SQLException {
        String sql = "SELECT id_usuario, nombre, email, telefono, password, rol, fecha_registro "
                + "FROM usuarios WHERE rol = 'Cliente' ORDER BY id_usuario";
        List<Usuario> usuarios = new ArrayList<>();
        try (Connection con = ConexionPostgres.obtenerConexion();
                PreparedStatement ps = con.prepareStatement(sql);
                ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Usuario u = mapearUsuario(rs);
                u.setPassword(rs.getString("password"));
                usuarios.add(u);
            }
        }
        return usuarios;
    }

    @Override
    public void insertar(Usuario usuario) throws SQLException {
        String hash = BCrypt.hashpw(usuario.getPassword(), BCrypt.gensalt());

        String rol = (usuario.getRol() == null || usuario.getRol().isBlank())
                ? "Cliente" : usuario.getRol();

        String sql = "INSERT INTO usuarios (nombre, email, telefono, password, rol, fecha_registro) "
                + "VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection con = ConexionPostgres.obtenerConexion();
                PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, usuario.getNombre());
            ps.setString(2, usuario.getEmail());
            ps.setString(3, usuario.getTelefono());
            ps.setString(4, hash);
            ps.setString(5, rol);
            ps.setObject(6, usuario.getFechaRegistro());
            ps.executeUpdate();

            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    usuario.setIdUsuario(rs.getInt(1));
                }
            }
            usuario.setRol(rol);
            usuario.setPassword(null);
        }
    }

    @Override
    public void actualizar(Usuario usuario) throws SQLException {
        String sql = "UPDATE usuarios SET nombre = ?, email = ?, telefono = ? "
                + "WHERE id_usuario = ?";
        try (Connection con = ConexionPostgres.obtenerConexion();
                PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, usuario.getNombre());
            ps.setString(2, usuario.getEmail());
            ps.setString(3, usuario.getTelefono());
            ps.setInt(4, usuario.getIdUsuario());
            ps.executeUpdate();
        }
    }

    public void cambiarPassword(int idUsuario, String passwordNuevoPlano) throws SQLException {
        String hash = BCrypt.hashpw(passwordNuevoPlano, BCrypt.gensalt());
        String sql = "UPDATE usuarios SET password = ? WHERE id_usuario = ?";
        try (Connection con = ConexionPostgres.obtenerConexion();
                PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, hash);
            ps.setInt(2, idUsuario);
            ps.executeUpdate();
        }
    }

    public void cambiarRol(int idUsuario, String nuevoRol) throws SQLException {
        String sql = "UPDATE usuarios SET rol = ? WHERE id_usuario = ?";
        try (Connection con = ConexionPostgres.obtenerConexion();
                PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, nuevoRol);
            ps.setInt(2, idUsuario);
            ps.executeUpdate();
        }
    }

    @Override
    public void eliminar(int idUsuario) throws SQLException {
        String sql = "DELETE FROM usuarios WHERE id_usuario = ?";
        try (Connection con = ConexionPostgres.obtenerConexion();
                PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idUsuario);
            ps.executeUpdate();
        }
    }

    private Usuario mapearUsuario(ResultSet rs) throws SQLException {
        Usuario c = new Usuario();
        c.setIdUsuario(rs.getInt("id_usuario"));
        c.setNombre(rs.getString("nombre"));
        c.setEmail(rs.getString("email"));
        c.setTelefono(rs.getString("telefono"));
        c.setRol(rs.getString("rol"));
        c.setFechaRegistro(rs.getObject("fecha_registro", java.time.LocalDate.class));
        return c;
    }
}