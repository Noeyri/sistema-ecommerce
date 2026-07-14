package com.mycompany.sistema.ecommerce.controlador;

import com.mycompany.sistema.ecommerce.dao.UsuarioDAO;
import com.mycompany.sistema.ecommerce.dao.UsuarioDAOImpl;
import com.mycompany.sistema.ecommerce.modelo.Usuario;
import com.mycompany.sistema.ecommerce.servicio.IntegracionServicio;
import jakarta.servlet.RequestDispatcher;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.regex.Pattern;

/*
   Registro publico de Clientes (ruta libre, sin sesion).
 
   A diferencia de /usuarios (exclusivo del Admin, para crear/editar
   cualquier usuario), esta ruta le permite a un visitante registrarse a
   si mismo como Cliente indicando Nombre, Email y Telefono, mas la
   contraseña necesaria para poder iniciar sesion despues (el modelo
   Usuario / LoginServlet la requieren para autenticar).
 
   Rutas:
     GET  /registro  -> muestra el formulario
     POST /registro   -> valida y crea el Cliente
 */
@WebServlet(name = "RegistroClienteServlet", urlPatterns = {"/registro"})
public class RegistroClienteServlet extends HttpServlet {

    private static final Pattern EMAIL_PATTERN =
            Pattern.compile("^[\\w.+-]+@[\\w-]+\\.[a-zA-Z]{2,}$");
    private static final Pattern TELEFONO_PATTERN =
            Pattern.compile("^[0-9+()\\-\\s]{6,20}$");

    private final UsuarioDAO usuarioDAO = new UsuarioDAOImpl();
    private final IntegracionServicio integracionServicio = new IntegracionServicio();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        RequestDispatcher rd = request.getRequestDispatcher("/vistas/usuario/registrarCliente.jsp");
        rd.forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String nombre = valorLimpio(request.getParameter("nombre"));
        String email = valorLimpio(request.getParameter("email"));
        String telefono = valorLimpio(request.getParameter("telefono"));
        String password = request.getParameter("password");
        String confirmarPassword = request.getParameter("confirmarPassword");

        String errorValidacion = validar(nombre, email, telefono, password, confirmarPassword);
        if (errorValidacion != null) {
            reenviarConError(request, response, errorValidacion, nombre, email, telefono);
            return;
        }

        try {
            if (usuarioDAO.buscarPorEmail(email) != null) {
                reenviarConError(request, response, "Ya existe una cuenta registrada con ese email.", nombre, email, telefono);
                return;
            }

            Usuario nuevoCliente = new Usuario(nombre, email, telefono, password, "Cliente", LocalDate.now());
            usuarioDAO.insertar(nuevoCliente);
            integracionServicio.asegurarPerfilMongo(nuevoCliente.getIdUsuario());

            request.setAttribute("exito", "¡Registro exitoso! Ya puedes iniciar sesión con tu email y contraseña.");
            request.getRequestDispatcher("/vistas/login.jsp").forward(request, response);

        } catch (SQLException e) {
            reenviarConError(request, response, "Error al registrar tu cuenta: " + e.getMessage(), nombre, email, telefono);
        }
    }

    /*
       Valida los datos del formulario de registro. Devuelve el mensaje de
       error correspondiente, o null si todo es valido.
     */
    private String validar(String nombre, String email, String telefono, String password, String confirmarPassword) {
        if (nombre == null || nombre.isBlank()) {
            return "El nombre es obligatorio.";
        }
        if (nombre.trim().length() < 3) {
            return "El nombre debe tener al menos 3 caracteres.";
        }
        if (email == null || email.isBlank() || !EMAIL_PATTERN.matcher(email).matches()) {
            return "Ingresa un email valido.";
        }
        if (telefono == null || telefono.isBlank() || !TELEFONO_PATTERN.matcher(telefono).matches()) {
            return "Ingresa un telefono valido (solo numeros, 6 a 20 caracteres).";
        }
        if (password == null || password.isBlank() || password.length() < 6) {
            return "La contraseña debe tener al menos 6 caracteres.";
        }
        if (!password.equals(confirmarPassword)) {
            return "Las contraseñas no coinciden.";
        }
        return null;
    }

    private String valorLimpio(String valor) {
        return (valor != null) ? valor.trim() : null;
    }

    private void reenviarConError(HttpServletRequest request, HttpServletResponse response,
            String error, String nombre, String email, String telefono)
            throws ServletException, IOException {
        request.setAttribute("error", error);
        request.setAttribute("nombre", nombre);
        request.setAttribute("email", email);
        request.setAttribute("telefono", telefono);
        request.getRequestDispatcher("/vistas/usuario/registrarCliente.jsp").forward(request, response);
    }
}