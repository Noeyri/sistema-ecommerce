package com.mycompany.sistema.ecommerce.dao;

import com.mycompany.sistema.ecommerce.modelo.Producto;
import java.sql.SQLException;
import java.util.List;

public interface ProductoDAO {

    Producto buscarPorId(int idProducto) throws SQLException;

    List<Producto> listarTodos() throws SQLException;

    void insertar(Producto producto) throws SQLException;

    void actualizar(Producto producto) throws SQLException;

    void eliminar(int idProducto) throws SQLException;

    void descontarStock(int idProducto, int cantidad) throws SQLException;
}