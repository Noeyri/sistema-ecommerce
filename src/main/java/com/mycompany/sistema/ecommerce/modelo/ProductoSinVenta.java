package com.mycompany.sistema.ecommerce.modelo;

// Fila de la lista "Productos sin ventas" (0 unidades vendidas hasta hoy).
public class ProductoSinVenta {

    private String codigo;
    private String nombre;
    private String categoria;
    private int stock;

    public ProductoSinVenta() {
    }

    public ProductoSinVenta(String codigo, String nombre, String categoria, int stock) {
        this.codigo = codigo;
        this.nombre = nombre;
        this.categoria = categoria;
        this.stock = stock;
    }

    public String getCodigo() { return codigo; }
    public void setCodigo(String codigo) { this.codigo = codigo; }
    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }
    public String getCategoria() { return categoria; }
    public void setCategoria(String categoria) { this.categoria = categoria; }
    public int getStock() { return stock; }
    public void setStock(int stock) { this.stock = stock; }
}