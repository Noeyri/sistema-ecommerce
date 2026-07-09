package com.mycompany.sistema.ecommerce.controlador;

import com.mycompany.sistema.ecommerce.dao.UsuarioDAO;
import com.mycompany.sistema.ecommerce.dao.UsuarioDAOImpl;
import com.mycompany.sistema.ecommerce.modelo.Usuario;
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
 * en usuarios.password).
 *
 */
@WebServlet(name = "LoginServlet", urlPatterns = {"/login"})
public class LoginServlet extends HttpServlet {

    private final UsuarioDAO usuarioDAO = new UsuarioDAOImpl();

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
            Usuario usuario = usuarioDAO.buscarPorEmail(email.trim());

            if (usuario == null || usuario.getPassword() == null
                    || !BCrypt.checkpw(password, usuario.getPassword())) {
                request.setAttribute("error", "Email o password incorrectos.");
                doGet(request, response);
                return;
            }

            // No queremos el hash flotando en la sesion mas de lo necesario
            usuario.setPassword(null);

            HttpSession session = request.getSession(true);
            session.setAttribute("usuario", usuario);

            response.sendRedirect(request.getContextPath() + "/vistas/menuPrincipal.jsp");

        } catch (SQLException e) {
            request.setAttribute("error", "Error de conexion con la base de datos: " + e.getMessage());
            doGet(request, response);
        }
    }
}