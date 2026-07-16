package com.mycompany.sistema.ecommerce.modelo;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class Pedido {

    public static final String PENDIENTE = "PENDIENTE";
    public static final String PROCESANDO = "PROCESANDO";
    public static final String ENTREGADO = "ENTREGADO";

    private int idPedido;
    private int idUsuario;
    private LocalDate fechaPedido;
    private BigDecimal total;
    private String estado = PENDIENTE;
    private List<DetallePedido> detalles = new ArrayList<>();
    private String nombreUsuario; // conveniencia para listaPedidos.jsp

    public Pedido() {
    }

    public Pedido(int idPedido, int idUsuario, LocalDate fechaPedido, BigDecimal total) {
        this.idPedido = idPedido;
        this.idUsuario = idUsuario;
        this.fechaPedido = fechaPedido;
        this.total = total;
    }

    public Pedido(int idUsuario, LocalDate fechaPedido, BigDecimal total) {
        this.idUsuario = idUsuario;
        this.fechaPedido = fechaPedido;
        this.total = total;
    }

    public int getIdPedido() { return idPedido; }
    public void setIdPedido(int idPedido) { this.idPedido = idPedido; }
    public int getIdUsuario() { return idUsuario; }
    public void setIdUsuario(int idUsuario) { this.idUsuario = idUsuario; }
    public LocalDate getFechaPedido() { return fechaPedido; }
    public void setFechaPedido(LocalDate fechaPedido) { this.fechaPedido = fechaPedido; }
    public BigDecimal getTotal() { return total; }
    public void setTotal(BigDecimal total) { this.total = total; }
    public String getEstado() { return estado; }
    public void setEstado(String estado) { this.estado = estado; }
    public List<DetallePedido> getDetalles() { return detalles; }
    public void setDetalles(List<DetallePedido> detalles) { this.detalles = detalles; }
    public String getNombreUsuario() { return nombreUsuario; }
    public void setNombreUsuario(String nombreUsuario) { this.nombreUsuario = nombreUsuario; }

    @Override
    public String toString() {
        return "Pedido{idPedido=" + idPedido + ", idUsuario=" + idUsuario + ", total=" + total + ", estado=" + estado + "}";
    }
}