package com.mycompany.sistema.ecommerce.servicio;

import com.mycompany.sistema.ecommerce.dao.ClienteDAO;
import com.mycompany.sistema.ecommerce.dao.ClienteDAOImpl;
import com.mycompany.sistema.ecommerce.dao.ClienteInfoDAO;
import com.mycompany.sistema.ecommerce.dao.ClienteInfoDAOImpl;
import com.mycompany.sistema.ecommerce.dao.PedidoDAO;
import com.mycompany.sistema.ecommerce.dao.PedidoDAOImpl;
import com.mycompany.sistema.ecommerce.modelo.Cliente;
import com.mycompany.sistema.ecommerce.modelo.ClienteInfo;
import com.mycompany.sistema.ecommerce.modelo.Pedido;
import java.sql.SQLException;
import java.util.List;

public class IntegracionServicio {

    private final ClienteDAO clienteDAO = new ClienteDAOImpl();
    private final ClienteInfoDAO clienteInfoDAO = new ClienteInfoDAOImpl();
    private final PedidoDAO pedidoDAO = new PedidoDAOImpl();

    public PerfilCliente obtenerPerfilCompleto(int idCliente) throws SQLException {
        Cliente cliente = clienteDAO.buscarPorId(idCliente);
        if (cliente == null) {
            return null;
        }

        List<Pedido> pedidos = pedidoDAO.listarPorCliente(idCliente);

        ClienteInfo info = clienteInfoDAO.buscarPorIdCliente(idCliente);
        if (info == null) {
            info = new ClienteInfo(idCliente);
        }

        return new PerfilCliente(cliente, pedidos, info);
    }

    public void eliminarClienteCompleto(int idCliente) throws SQLException {
        clienteDAO.eliminar(idCliente);
        clienteInfoDAO.eliminarPorIdCliente(idCliente);
    }

    public void agregarComentario(int idCliente, String texto) {
        clienteInfoDAO.agregarComentario(idCliente, texto);
    }

    public static class PerfilCliente {

        private final Cliente cliente;
        private final List<Pedido> pedidos;
        private final ClienteInfo info;

        public PerfilCliente(Cliente cliente, List<Pedido> pedidos, ClienteInfo info) {
            this.cliente = cliente;
            this.pedidos = pedidos;
            this.info = info;
        }

        public Cliente getCliente() { return cliente; }
        public List<Pedido> getPedidos() { return pedidos; }
        public ClienteInfo getInfo() { return info; }
    }
}