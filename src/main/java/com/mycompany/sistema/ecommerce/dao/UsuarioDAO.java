package com.mycompany.sistema.ecommerce.dao;

import com.mycompany.sistema.ecommerce.modelo.Usuario;
import java.sql.SQLException;
import java.util.List;

public interface UsuarioDAO {

    Usuario buscarPorId(int idUsuario) throws SQLException;

    // Incluye el hash de password en el Usuario devuelto (uso interno para login).
    // No usar este resultado para mostrar datos del usuario en pantalla.
    Usuario buscarPorEmail(String email) throws SQLException;

    List<Usuario> listarTodos() throws SQLException;

    // Solo usuarios con rol = 'Cliente' (filtrado en SQL, no en Java), para
    // el reporte de Clientes y para los respaldos del modulo de Reportes.
    List<Usuario> listarClientes() throws SQLException;

    // Igual que listarClientes(), pero incluye el hash de password.
    // Uso EXCLUSIVO del respaldo/backup SQL de clientes (ExportServlet);
    // no usar este resultado para mostrar datos en pantalla.
    List<Usuario> listarClientesConPassword() throws SQLException;

    void insertar(Usuario usuario) throws SQLException;

    void actualizar(Usuario usuario) throws SQLException;

    void eliminar(int idUsuario) throws SQLException;
}