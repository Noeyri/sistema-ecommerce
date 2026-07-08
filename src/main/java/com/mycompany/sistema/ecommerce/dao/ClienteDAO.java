package com.mycompany.sistema.ecommerce.dao;

import com.mycompany.sistema.ecommerce.modelo.Cliente;
import java.sql.SQLException;
import java.util.List;

public interface ClienteDAO {

    Cliente buscarPorId(int idCliente) throws SQLException;

    // Incluye el hash de password en el Cliente devuelto (uso interno para login).
    // No usar este resultado para mostrar datos del cliente en pantalla.
    Cliente buscarPorEmail(String email) throws SQLException;

    List<Cliente> listarTodos() throws SQLException;

    void insertar(Cliente cliente) throws SQLException;

    void actualizar(Cliente cliente) throws SQLException;

    void eliminar(int idCliente) throws SQLException;
}