package com.mycompany.sistema.ecommerce.modelo;

import java.math.BigDecimal;

// Tarjetas KPI en la parte superior del dashboard de ventas.
public class ResumenVentas {

    private int totalPedidos;
    private BigDecimal totalIngresos;
    private int totalUnidadesVendidas;
    private BigDecimal ticketPromedio;
    private int productosSinVentas;

    public ResumenVentas() {
    }

    public ResumenVentas(int totalPedidos, BigDecimal totalIngresos, int totalUnidadesVendidas,
            BigDecimal ticketPromedio, int productosSinVentas) {
        this.totalPedidos = totalPedidos;
        this.totalIngresos = totalIngresos;
        this.totalUnidadesVendidas = totalUnidadesVendidas;
        this.ticketPromedio = ticketPromedio;
        this.productosSinVentas = productosSinVentas;
    }

    public int getTotalPedidos() { return totalPedidos; }
    public void setTotalPedidos(int totalPedidos) { this.totalPedidos = totalPedidos; }
    public BigDecimal getTotalIngresos() { return totalIngresos; }
    public void setTotalIngresos(BigDecimal totalIngresos) { this.totalIngresos = totalIngresos; }
    public int getTotalUnidadesVendidas() { return totalUnidadesVendidas; }
    public void setTotalUnidadesVendidas(int totalUnidadesVendidas) { this.totalUnidadesVendidas = totalUnidadesVendidas; }
    public BigDecimal getTicketPromedio() { return ticketPromedio; }
    public void setTicketPromedio(BigDecimal ticketPromedio) { this.ticketPromedio = ticketPromedio; }
    public int getProductosSinVentas() { return productosSinVentas; }
    public void setProductosSinVentas(int productosSinVentas) { this.productosSinVentas = productosSinVentas; }
}