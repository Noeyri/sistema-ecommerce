package com.mycompany.sistema.ecommerce.dao;

import com.mycompany.sistema.ecommerce.modelo.Pedido;
import java.sql.SQLException;
import java.util.List;

public interface PedidoDAO {

    Pedido buscarPorId(int idPedido) throws SQLException;

    List<Pedido> listarPorUsuario(int idUsuario) throws SQLException;

    List<Pedido> listarTodos() throws SQLException;

    void insertar(Pedido pedido) throws SQLException;

    void eliminar(int idPedido) throws SQLException;

    void actualizarEstado(int idPedido, String estado) throws SQLException;
}