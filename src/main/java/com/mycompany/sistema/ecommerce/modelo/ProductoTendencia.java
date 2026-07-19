package com.mycompany.sistema.ecommerce.modelo;

import java.math.BigDecimal;

// Fila del ranking "Tendencia - mas vendidos" (grafica de barras horizontal).
public class ProductoTendencia {

    private String codigo;
    private String nombre;
    private String categoria;
    private int unidades;
    private BigDecimal ingresos;

    public ProductoTendencia() {
    }

    public ProductoTendencia(String codigo, String nombre, String categoria, int unidades, BigDecimal ingresos) {
        this.codigo = codigo;
        this.nombre = nombre;
        this.categoria = categoria;
        this.unidades = unidades;
        this.ingresos = ingresos;
    }

    public String getCodigo() { return codigo; }
    public void setCodigo(String codigo) { this.codigo = codigo; }
    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }
    public String getCategoria() { return categoria; }
    public void setCategoria(String categoria) { this.categoria = categoria; }
    public int getUnidades() { return unidades; }
    public void setUnidades(int unidades) { this.unidades = unidades; }
    public BigDecimal getIngresos() { return ingresos; }
    public void setIngresos(BigDecimal ingresos) { this.ingresos = ingresos; }
}