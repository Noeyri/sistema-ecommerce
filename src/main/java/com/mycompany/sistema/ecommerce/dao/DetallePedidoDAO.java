package com.mycompany.sistema.ecommerce.dao;

import com.mycompany.sistema.ecommerce.modelo.DetallePedido;
import java.sql.SQLException;
import java.util.List;

public interface DetallePedidoDAO {

    List<DetallePedido> listarPorPedido(int idPedido) throws SQLException;

    void insertar(DetallePedido detalle) throws SQLException;

    void eliminarPorPedido(int idPedido) throws SQLException;

    // Agregacion SQL (GROUP BY) para el reporte unificado de "Productos".
    // vista: "total" (todos los productos), "mas" (3 mas vendidos) o
    // "menos" (3 menos vendidos). Usa LEFT JOIN desde productos para que
    // los productos sin ventas tambien aparezcan (con 0 unidades) en
    // "total" y puedan salir como "menos vendidos".
    List<DetallePedido> ventasPorProducto(String vista) throws SQLException;
}