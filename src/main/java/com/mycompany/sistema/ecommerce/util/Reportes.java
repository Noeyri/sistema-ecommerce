package com.mycompany.sistema.ecommerce.util;

import com.mycompany.sistema.ecommerce.modelo.Usuario;
import com.mycompany.sistema.ecommerce.modelo.UsuarioInfo;
import com.mycompany.sistema.ecommerce.modelo.DetallePedido;
import com.mycompany.sistema.ecommerce.modelo.Pedido;
import java.math.BigDecimal;
import java.util.List;

public class Reportes {

    private Reportes() {
        // Clase utilitaria: no se instancia
    }

    public static BigDecimal totalComprado(List<Pedido> pedidos) {
        BigDecimal total = BigDecimal.ZERO;
        if (pedidos == null) {
            return total;
        }
        for (Pedido p : pedidos) {
            if (p.getTotal() != null) {
                total = total.add(p.getTotal());
            }
        }
        return total;
    }

    public static int unidadesVendidas(List<DetallePedido> detalles, int idProducto) {
        int total = 0;
        if (detalles == null) {
            return total;
        }
        for (DetallePedido d : detalles) {
            if (d.getIdProducto() == idProducto) {
                total += d.getCantidad();
            }
        }
        return total;
    }

    public static String resumenUsuario(Usuario usuario, UsuarioInfo info, List<Pedido> pedidos) {
        int cantidadComentarios = (info != null && info.getComentarios() != null)
                ? info.getComentarios().size() : 0;
        int cantidadPedidos = (pedidos != null) ? pedidos.size() : 0;

        return String.format("%s (%s) - %d pedidos, total %s, %d comentarios",
                usuario.getNombre(),
                usuario.getEmail(),
                cantidadPedidos,
                totalComprado(pedidos),
                cantidadComentarios);
    }
}