package com.mycompany.sistema.ecommerce.modelo;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class Pedido {

    private int idPedido;
    private int idCliente;
    private LocalDate fechaPedido;
    private BigDecimal total;
    private List<DetallePedido> detalles = new ArrayList<>();
    private String nombreCliente; // conveniencia para listaPedidos.jsp

    public Pedido() {
    }

    public Pedido(int idPedido, int idCliente, LocalDate fechaPedido, BigDecimal total) {
        this.idPedido = idPedido;
        this.idCliente = idCliente;
        this.fechaPedido = fechaPedido;
        this.total = total;
    }

    public Pedido(int idCliente, LocalDate fechaPedido, BigDecimal total) {
        this.idCliente = idCliente;
        this.fechaPedido = fechaPedido;
        this.total = total;
    }

    public int getIdPedido() { return idPedido; }
    public void setIdPedido(int idPedido) { this.idPedido = idPedido; }
    public int getIdCliente() { return idCliente; }
    public void setIdCliente(int idCliente) { this.idCliente = idCliente; }
    public LocalDate getFechaPedido() { return fechaPedido; }
    public void setFechaPedido(LocalDate fechaPedido) { this.fechaPedido = fechaPedido; }
    public BigDecimal getTotal() { return total; }
    public void setTotal(BigDecimal total) { this.total = total; }
    public List<DetallePedido> getDetalles() { return detalles; }
    public void setDetalles(List<DetallePedido> detalles) { this.detalles = detalles; }
    public String getNombreCliente() { return nombreCliente; }
    public void setNombreCliente(String nombreCliente) { this.nombreCliente = nombreCliente; }

    @Override
    public String toString() {
        return "Pedido{idPedido=" + idPedido + ", idCliente=" + idCliente + ", total=" + total + "}";
    }
}