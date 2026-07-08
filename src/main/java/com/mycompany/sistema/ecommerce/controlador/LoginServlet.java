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
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import java.sql.SQLException;
import org.mindrot.jbcrypt.BCrypt;

/*
 * Servlet de login. Autentica por email + password (hash BCrypt guardado
 * en clientes.password).
 *
 */
@WebServlet(name = "LoginServlet", urlPatterns = {"/login"})
public class LoginServlet extends HttpServlet {

    private final ClienteDAO clienteDAO = new ClienteDAOImpl();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        RequestDispatcher rd = request.getRequestDispatcher("/vistas/login.jsp");
        rd.forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String email = request.getParameter("email");
        String password = request.getParameter("password");

        if (email == null || email.isBlank() || password == null || password.isBlank()) {
            request.setAttribute("error", "Debes ingresar email y password.");
            doGet(request, response);
            return;
        }

        try {
            Cliente cliente = clienteDAO.buscarPorEmail(email.trim());

            if (cliente == null || cliente.getPassword() == null
                    || !BCrypt.checkpw(password, cliente.getPassword())) {
                request.setAttribute("error", "Email o password incorrectos.");
                doGet(request, response);
                return;
            }

            // No queremos el hash flotando en la sesion mas de lo necesario
            cliente.setPassword(null);

            HttpSession session = request.getSession(true);
            session.setAttribute("cliente", cliente);

            response.sendRedirect(request.getContextPath() + "/vistas/menuPrincipal.jsp");

        } catch (SQLException e) {
            request.setAttribute("error", "Error de conexion con la base de datos: " + e.getMessage());
            doGet(request, response);
        }
    }
}