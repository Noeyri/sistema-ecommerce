package com.mycompany.sistema.ecommerce.controlador;

import com.mycompany.sistema.ecommerce.dao.ClienteDAO;
import com.mycompany.sistema.ecommerce.dao.ClienteDAOImpl;
import com.mycompany.sistema.ecommerce.modelo.Cliente;
import jakarta.servlet.RequestDispatcher;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.SQLException;
import java.time.LocalDate;

/*
 * CRUD de clientes (tabla PostgreSQL "clientes").
 * Rutas:
 *   GET  /clientes                -> lista todos los clientes
 *   GET  /clientes?accion=nuevo   -> muestra formulario de registro
 *   GET  /clientes?accion=editar&id=..  -> precarga formulario con el cliente
 *   POST /clientes?accion=guardar -> inserta o actualiza segun venga o no "idCliente"
 *   GET  /clientes?accion=eliminar&id=.. -> elimina cliente
 *
 */
@WebServlet(name = "ClienteServlet", urlPatterns = {"/clientes"})
public class ClienteServlet extends HttpServlet {

    private final ClienteDAO clienteDAO = new ClienteDAOImpl();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String accion = request.getParameter("accion");
        if (accion == null) {
            accion = "listar";
        }

        try {
            switch (accion) {
                case "nuevo":
                    request.getRequestDispatcher("/vistas/cliente/registrarCliente.jsp")
                            .forward(request, response);
                    break;

                case "editar":
                    int idEditar = Integer.parseInt(request.getParameter("id"));
                    Cliente cliente = clienteDAO.buscarPorId(idEditar);
                    if (cliente == null) {
                        request.setAttribute("error", "No se encontro el cliente solicitado.");
                        listar(request, response);
                        return;
                    }
                    request.setAttribute("cliente", cliente);
                    request.getRequestDispatcher("/vistas/cliente/registrarCliente.jsp")
                            .forward(request, response);
                    break;

                case "eliminar":
                    int idEliminar = Integer.parseInt(request.getParameter("id"));
                    clienteDAO.eliminar(idEliminar);
                    response.sendRedirect(request.getContextPath() + "/clientes");
                    break;

                case "listar":
                default:
                    listar(request, response);
                    break;
            }
        } catch (SQLException e) {
            request.setAttribute("error", "Error de base de datos: " + e.getMessage());
            listar(request, response);
        } catch (NumberFormatException e) {
            request.setAttribute("error", "Id de cliente invalido.");
            listar(request, response);
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String idParam = request.getParameter("idCliente");
        String nombre = request.getParameter("nombre");
        String email = request.getParameter("email");
        String telefono = request.getParameter("telefono");
        String password = request.getParameter("password");
        String confirmarPassword = request.getParameter("confirmarPassword");

        if (nombre == null || nombre.isBlank() || email == null || email.isBlank()) {
            request.setAttribute("error", "Nombre y email son obligatorios.");
            request.getRequestDispatcher("/vistas/cliente/registrarCliente.jsp")
                    .forward(request, response);
            return;
        }

        // El password solo es obligatorio al crear un cliente nuevo.
        // En edicion se deja en blanco si no se quiere cambiar.
        boolean esNuevo = (idParam == null || idParam.isBlank());
        if (esNuevo && (password == null || password.isBlank())) {
            request.setAttribute("error", "El password es obligatorio.");
            request.getRequestDispatcher("/vistas/cliente/registrarCliente.jsp")
                    .forward(request, response);
            return;
        }
        if (password != null && !password.isBlank() && !password.equals(confirmarPassword)) {
            request.setAttribute("error", "Las contraseñas no coinciden.");
            request.getRequestDispatcher("/vistas/cliente/registrarCliente.jsp")
                    .forward(request, response);
            return;
        }

        try {
            if (esNuevo) {
                Cliente nuevo = new Cliente(nombre.trim(), email.trim(), telefono, password, LocalDate.now());
                clienteDAO.insertar(nuevo);
            } else {
                Cliente existente = new Cliente();
                existente.setIdCliente(Integer.parseInt(idParam));
                existente.setNombre(nombre.trim());
                existente.setEmail(email.trim());
                existente.setTelefono(telefono);
                clienteDAO.actualizar(existente);

                if (password != null && !password.isBlank()) {
                    // ClienteDAOImpl.cambiarPassword no esta en la interfaz ClienteDAO,
                    // asi que aca se necesita el tipo concreto.
                    ((ClienteDAOImpl) clienteDAO).cambiarPassword(existente.getIdCliente(), password);
                }
            }
            response.sendRedirect(request.getContextPath() + "/clientes");

        } catch (SQLException e) {
            request.setAttribute("error", "Error al guardar el cliente: " + e.getMessage());
            request.getRequestDispatcher("/vistas/cliente/registrarCliente.jsp")
                    .forward(request, response);
        }
    }

    private void listar(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        try {
            request.setAttribute("clientes", clienteDAO.listarTodos());
        } catch (SQLException e) {
            request.setAttribute("error", "Error al listar clientes: " + e.getMessage());
        }
        RequestDispatcher rd = request.getRequestDispatcher("/vistas/cliente/listaClientes.jsp");
        rd.forward(request, response);
    }
}