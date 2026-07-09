package com.mycompany.sistema.ecommerce.modelo;

import java.math.BigDecimal;

/**
 * Linea del carrito de compras. Vive unicamente en la sesion HTTP del
 * Cliente (no se persiste) hasta que se confirma el pedido, momento en el
 * cual se traduce a un Pedido + DetallePedido en PostgreSQL.
 */
public class ItemCarrito {

    private int idProducto;
    private String nombreProducto;
    private BigDecimal precioUnitario;
    private int cantidad;

    public ItemCarrito() {
    }

    public ItemCarrito(int idProducto, String nombreProducto, BigDecimal precioUnitario, int cantidad) {
        this.idProducto = idProducto;
        this.nombreProducto = nombreProducto;
        this.precioUnitario = precioUnitario;
        this.cantidad = cantidad;
    }

    public int getIdProducto() { return idProducto; }
    public void setIdProducto(int idProducto) { this.idProducto = idProducto; }
    public String getNombreProducto() { return nombreProducto; }
    public void setNombreProducto(String nombreProducto) { this.nombreProducto = nombreProducto; }
    public BigDecimal getPrecioUnitario() { return precioUnitario; }
    public void setPrecioUnitario(BigDecimal precioUnitario) { this.precioUnitario = precioUnitario; }
    public int getCantidad() { return cantidad; }
    public void setCantidad(int cantidad) { this.cantidad = cantidad; }

    public BigDecimal getSubtotal() {
        return precioUnitario.multiply(BigDecimal.valueOf(cantidad));
    }
}
