package com.mycompany.sistema.ecommerce.modelo;

import java.math.BigDecimal;

// Fila del dashboard "Ventas por categoria" (grafica de dona/torta).
public class VentaCategoria {

    private String categoria;
    private int unidades;
    private BigDecimal ingresos;

    public VentaCategoria() {
    }

    public VentaCategoria(String categoria, int unidades, BigDecimal ingresos) {
        this.categoria = categoria;
        this.unidades = unidades;
        this.ingresos = ingresos;
    }

    public String getCategoria() { return categoria; }
    public void setCategoria(String categoria) { this.categoria = categoria; }
    public int getUnidades() { return unidades; }
    public void setUnidades(int unidades) { this.unidades = unidades; }
    public BigDecimal getIngresos() { return ingresos; }
    public void setIngresos(BigDecimal ingresos) { this.ingresos = ingresos; }
}