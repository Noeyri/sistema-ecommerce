package com.mycompany.sistema.ecommerce.servicio;

import com.mycompany.sistema.ecommerce.dao.UsuarioDAO;
import com.mycompany.sistema.ecommerce.dao.UsuarioDAOImpl;
import com.mycompany.sistema.ecommerce.dao.UsuarioInfoDAO;
import com.mycompany.sistema.ecommerce.dao.UsuarioInfoDAOImpl;
import com.mycompany.sistema.ecommerce.dao.PedidoDAO;
import com.mycompany.sistema.ecommerce.dao.PedidoDAOImpl;
import com.mycompany.sistema.ecommerce.modelo.Usuario;
import com.mycompany.sistema.ecommerce.modelo.UsuarioInfo;
import com.mycompany.sistema.ecommerce.modelo.Pedido;
import java.sql.SQLException;
import java.util.List;

public class IntegracionServicio {

    private final UsuarioDAO usuarioDAO = new UsuarioDAOImpl();
    private final UsuarioInfoDAO usuarioInfoDAO = new UsuarioInfoDAOImpl();
    private final PedidoDAO pedidoDAO = new PedidoDAOImpl();

    public PerfilUsuario obtenerPerfilCompleto(int idUsuario) throws SQLException {
        Usuario usuario = usuarioDAO.buscarPorId(idUsuario);
        if (usuario == null) {
            return null;
        }

        List<Pedido> pedidos = pedidoDAO.listarPorUsuario(idUsuario);

        UsuarioInfo info = usuarioInfoDAO.buscarPorIdUsuario(idUsuario);
        if (info == null) {
            info = new UsuarioInfo(idUsuario);
            info.setPreferencias(new UsuarioInfo.Preferencias("ES", "Efectivo", false));
        }

        return new PerfilUsuario(usuario, pedidos, info);
    }

    public void eliminarUsuarioCompleto(int idUsuario) throws SQLException {
        usuarioDAO.eliminar(idUsuario);
        usuarioInfoDAO.eliminarPorIdUsuario(idUsuario);
    }

    public void agregarComentario(int idUsuario, int idPedido, String texto) throws SQLException {
        Pedido pedido = pedidoDAO.buscarPorId(idPedido);
        if (pedido == null || pedido.getIdUsuario() != idUsuario) {
            // El pedido no existe o no pertenece a este usuario: se ignora.
            return;
        }
        if (!Pedido.ENTREGADO.equals(pedido.getEstado())) {
            // Solo se puede comentar un pedido una vez que el Admin lo
            // marco como entregado.
            return;
        }
        usuarioInfoDAO.agregarComentario(idUsuario, idPedido, texto);
    }

    public void eliminarComentario(int idUsuario, String idComentario) {
        usuarioInfoDAO.eliminarComentario(idUsuario, idComentario);
    }

    public void actualizarPreferencias(int idUsuario, String idioma, String metodoPago, boolean notificaciones) {
        usuarioInfoDAO.actualizarPreferencias(idUsuario, idioma, metodoPago, notificaciones);
    }

    public void asegurarPerfilMongo(int idUsuario) throws SQLException {
        UsuarioInfo existente = usuarioInfoDAO.buscarPorIdUsuario(idUsuario);
        if (existente != null) {
            return;
        }

        UsuarioInfo info = new UsuarioInfo(idUsuario);
        info.setPreferencias(new UsuarioInfo.Preferencias("ES", "Efectivo", false));
        usuarioInfoDAO.guardar(info);
    }

    public static class PerfilUsuario {

        private final Usuario usuario;
        private final List<Pedido> pedidos;
        private final UsuarioInfo info;

        public PerfilUsuario(Usuario usuario, List<Pedido> pedidos, UsuarioInfo info) {
            this.usuario = usuario;
            this.pedidos = pedidos;
            this.info = info;
        }

        public Usuario getUsuario() { return usuario; }
        public List<Pedido> getPedidos() { return pedidos; }
        public UsuarioInfo getInfo() { return info; }
    }
}