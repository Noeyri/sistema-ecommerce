package com.mycompany.sistema.ecommerce.dao;

import com.mycompany.sistema.ecommerce.modelo.DetallePedido;
import java.sql.SQLException;
import java.util.List;

public interface DetallePedidoDAO {

    List<DetallePedido> listarPorPedido(int idPedido) throws SQLException;

    void insertar(DetallePedido detalle) throws SQLException;

    void eliminarPorPedido(int idPedido) throws SQLException;

    // Agregacion SQL (GROUP BY) para el reporte de productos mas vendidos.
    List<DetallePedido> unidadesVendidasPorProducto() throws SQLException;
}