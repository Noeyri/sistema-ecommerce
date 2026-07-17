package com.mycompany.sistema.ecommerce.util;

import com.mycompany.sistema.ecommerce.dao.PedidoDAO;
import com.mycompany.sistema.ecommerce.dao.PedidoDAOImpl;
import com.mycompany.sistema.ecommerce.dao.UsuarioDAO;
import com.mycompany.sistema.ecommerce.dao.UsuarioDAOImpl;
import com.mycompany.sistema.ecommerce.dao.UsuarioInfoDAO;
import com.mycompany.sistema.ecommerce.dao.UsuarioInfoDAOImpl;
import com.mycompany.sistema.ecommerce.modelo.Usuario;
import com.mycompany.sistema.ecommerce.modelo.UsuarioInfo;
import com.mycompany.sistema.ecommerce.modelo.DetallePedido;
import com.mycompany.sistema.ecommerce.modelo.Pedido;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class Reportes {

    private Reportes() {
        // Clase utilitaria: no se instancia
    }

    /*
        Reporte "Clientes" del modulo de Reportes: combina, para cada
        usuario, sus datos relacionales (PostgreSQL: usuarios + pedidos)
        con sus datos no estructurados (MongoDB: comentarios + preferencias),
        usando id_usuario como llave integral. 
     */
    public static List<FilaReporteCliente> reporteClientes() throws SQLException {
        UsuarioDAO usuarioDAO = new UsuarioDAOImpl();
        PedidoDAO pedidoDAO = new PedidoDAOImpl();
        UsuarioInfoDAO usuarioInfoDAO = new UsuarioInfoDAOImpl();

        List<Pedido> todosLosPedidos = pedidoDAO.listarTodos();
        Map<Integer, List<Pedido>> pedidosPorUsuario = new HashMap<>();
        for (Pedido p : todosLosPedidos) {
            pedidosPorUsuario.computeIfAbsent(p.getIdUsuario(), k -> new ArrayList<>()).add(p);
        }

        List<FilaReporteCliente> filas = new ArrayList<>();
        for (Usuario usuario : usuarioDAO.listarClientes()) {
            List<Pedido> pedidosUsuario = pedidosPorUsuario.getOrDefault(usuario.getIdUsuario(), List.of());
            UsuarioInfo info = usuarioInfoDAO.buscarPorIdUsuario(usuario.getIdUsuario());

            int comentarios = (info != null && info.getComentarios() != null) ? info.getComentarios().size() : 0;
            String idioma = (info != null && info.getPreferencias() != null) ? info.getPreferencias().getIdioma() : "-";
            String metodoPago = (info != null && info.getPreferencias() != null) ? info.getPreferencias().getMetodoPago() : "-";

            filas.add(new FilaReporteCliente(
                    usuario.getIdUsuario(),
                    usuario.getNombre(),
                    usuario.getRol(),
                    pedidosUsuario.size(),
                    totalComprado(pedidosUsuario),
                    comentarios,
                    idioma,
                    metodoPago));
        }
        return filas;
    }

    public static class FilaReporteCliente {
        private final int idUsuario;
        private final String nombre;
        private final String rol;
        private final int cantidadPedidos;
        private final BigDecimal totalComprado;
        private final int cantidadComentarios;
        private final String idioma;
        private final String metodoPago;

        public FilaReporteCliente(int idUsuario, String nombre, String rol, int cantidadPedidos,
                BigDecimal totalComprado, int cantidadComentarios, String idioma, String metodoPago) {
            this.idUsuario = idUsuario;
            this.nombre = nombre;
            this.rol = rol;
            this.cantidadPedidos = cantidadPedidos;
            this.totalComprado = totalComprado;
            this.cantidadComentarios = cantidadComentarios;
            this.idioma = idioma;
            this.metodoPago = metodoPago;
        }

        public int getIdUsuario() { return idUsuario; }
        public String getNombre() { return nombre; }
        public String getRol() { return rol; }
        public int getCantidadPedidos() { return cantidadPedidos; }
        public BigDecimal getTotalComprado() { return totalComprado; }
        public int getCantidadComentarios() { return cantidadComentarios; }
        public String getIdioma() { return idioma; }
        public String getMetodoPago() { return metodoPago; }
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