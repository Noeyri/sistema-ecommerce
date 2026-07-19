package com.mycompany.sistema.ecommerce.modelo;

import java.math.BigDecimal;

/*
    Fila del dashboard "Ventas por periodo": una fecha ya truncada a
    semana/mes/anio (segun lo que haya pedido el usuario), cuantos
    pedidos cayeron ahi y cuanto sumaron en ingresos. Alimenta la
    grafica combinada de barras (ingresos) + linea (pedidos) en
    Reportes > Productos.
 */
public class VentaPeriodo {

    private String etiqueta;
    private int cantidadPedidos;
    private BigDecimal ingresos;

    public VentaPeriodo() {
    }

    public VentaPeriodo(String etiqueta, int cantidadPedidos, BigDecimal ingresos) {
        this.etiqueta = etiqueta;
        this.cantidadPedidos = cantidadPedidos;
        this.ingresos = ingresos;
    }

    public String getEtiqueta() { return etiqueta; }
    public void setEtiqueta(String etiqueta) { this.etiqueta = etiqueta; }
    public int getCantidadPedidos() { return cantidadPedidos; }
    public void setCantidadPedidos(int cantidadPedidos) { this.cantidadPedidos = cantidadPedidos; }
    public BigDecimal getIngresos() { return ingresos; }
    public void setIngresos(BigDecimal ingresos) { this.ingresos = ingresos; }
}