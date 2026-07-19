package com.mycompany.sistema.ecommerce.modelo;

import java.math.BigDecimal;

public class Producto {

    private int idProducto;
    private String codigo;
    private String nombre;
    private String categoria;
    private String marca;
    private String modelo;
    private BigDecimal precio;
    private int stock;

    public Producto() {
    }

    public Producto(int idProducto, String codigo, String nombre, String categoria,
            String marca, String modelo, BigDecimal precio, int stock) {
        this.idProducto = idProducto;
        this.codigo = codigo;
        this.nombre = nombre;
        this.categoria = categoria;
        this.marca = marca;
        this.modelo = modelo;
        this.precio = precio;
        this.stock = stock;
    }

    public Producto(String codigo, String nombre, String categoria, String marca,
            String modelo, BigDecimal precio, int stock) {
        this.codigo = codigo;
        this.nombre = nombre;
        this.categoria = categoria;
        this.marca = marca;
        this.modelo = modelo;
        this.precio = precio;
        this.stock = stock;
    }

    public int getIdProducto() { return idProducto; }
    public void setIdProducto(int idProducto) { this.idProducto = idProducto; }
    public String getCodigo() { return codigo; }
    public void setCodigo(String codigo) { this.codigo = codigo; }
    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }
    public String getCategoria() { return categoria; }
    public void setCategoria(String categoria) { this.categoria = categoria; }
    public String getMarca() { return marca; }
    public void setMarca(String marca) { this.marca = marca; }
    public String getModelo() { return modelo; }
    public void setModelo(String modelo) { this.modelo = modelo; }
    public BigDecimal getPrecio() { return precio; }
    public void setPrecio(BigDecimal precio) { this.precio = precio; }
    public int getStock() { return stock; }
    public void setStock(int stock) { this.stock = stock; }

    /*
       Estado comercial calculado en base al stock actual: nunca se guarda
       en la BD, asi que jamas queda desincronizado de la cantidad real.
     */
    public String getEstado() {
        return stock > 0 ? "Disponible" : "Agotado";
    }

    @Override
    public String toString() {
        return "Producto{idProducto=" + idProducto + ", codigo=" + codigo + ", nombre=" + nombre
                + ", categoria=" + categoria + ", marca=" + marca + ", modelo=" + modelo
                + ", precio=" + precio + ", stock=" + stock + "}";
    }
}