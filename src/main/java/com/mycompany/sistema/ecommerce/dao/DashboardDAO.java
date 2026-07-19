package com.mycompany.sistema.ecommerce.dao;

import com.mycompany.sistema.ecommerce.modelo.ProductoSinVenta;
import com.mycompany.sistema.ecommerce.modelo.ProductoTendencia;
import com.mycompany.sistema.ecommerce.modelo.ResumenVentas;
import com.mycompany.sistema.ecommerce.modelo.VentaCategoria;
import com.mycompany.sistema.ecommerce.modelo.VentaPeriodo;
import java.sql.SQLException;
import java.util.List;

/*
    Agregaciones SQL (GROUP BY) que alimentan el dashboard tipo Power BI
    de Reportes > Productos. Todo se calcula al vuelo contra PostgreSQL,
    nada se guarda: asi las graficas siempre reflejan el estado actual
    de "pedidos" + "detalle_pedido" + "productos".
 */
public interface DashboardDAO {

    // periodo: "semana" | "mes" | "anio" (usa date_trunc de Postgres)
    List<VentaPeriodo> ventasPorPeriodo(String periodo) throws SQLException;

    List<VentaCategoria> ventasPorCategoria() throws SQLException;

    List<ProductoTendencia> tendenciaMasVendidos(int limite) throws SQLException;

    List<ProductoSinVenta> productosSinVentas() throws SQLException;

    ResumenVentas resumenGeneral() throws SQLException;
}