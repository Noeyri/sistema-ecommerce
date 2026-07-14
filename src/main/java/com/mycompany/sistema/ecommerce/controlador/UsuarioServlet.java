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
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import java.sql.SQLException;
import java.time.LocalDate;

@WebServlet(name = "UsuarioServlet", urlPatterns = {"/usuarios"})
public class UsuarioServlet extends HttpServlet {

    private final UsuarioDAO usuarioDAO = new UsuarioDAOImpl();
    private final IntegracionServicio integracionServicio = new IntegracionServicio();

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
                    // Fix bug de sobreescritura: se fija explicitamente un
                    // Usuario vacio en el request para que EL no caiga por
                    // scope hasta sessionScope.usuario.
                    request.setAttribute("usuario", new Usuario());
                    request.getRequestDispatcher("/vistas/usuario/registrarUsuario.jsp")
                            .forward(request, response);
                    break;

                case "crearAdmin":
                    // Protegido por RolFilter: solo llega aca si el que pide es Admin.
                    request.setAttribute("usuario", new Usuario());
                    request.setAttribute("esAltaAdmin", true);
                    request.getRequestDispatcher("/vistas/usuario/registrarUsuario.jsp")
                            .forward(request, response);
                    break;

                case "editar":
                    int idEditar = Integer.parseInt(request.getParameter("id"));
                    Usuario usuario = usuarioDAO.buscarPorId(idEditar);
                    if (usuario == null) {
                        request.setAttribute("error", "No se encontro el usuario solicitado.");
                        listar(request, response);
                        return;
                    }
                    // Un Admin no puede acceder a los datos personales de un
                    // Cliente para editarlos; solo puede editar cuentas Admin.
                    if (!usuario.isAdmin()) {
                        request.setAttribute("error", "No tienes permisos para editar los datos personales de un Cliente.");
                        listar(request, response);
                        return;
                    }
                    request.setAttribute("usuario", usuario);
                    request.getRequestDispatcher("/vistas/usuario/registrarUsuario.jsp")
                            .forward(request, response);
                    break;

                case "eliminar":
                    int idEliminar = Integer.parseInt(request.getParameter("id"));
                    integracionServicio.eliminarUsuarioCompleto(idEliminar);
                    response.sendRedirect(request.getContextPath() + "/usuarios");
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
            request.setAttribute("error", "Id de usuario invalido.");
            listar(request, response);
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String accionPost = request.getParameter("accion");
        boolean esAltaAdmin = "crearAdmin".equals(accionPost);

        if (esAltaAdmin && !esAdminEnSesion(request)) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN,
                    "Solo un Admin puede crear otro Admin.");
            return;
        }

        String idParam = request.getParameter("idUsuario");
        String nombre = request.getParameter("nombre");
        String email = request.getParameter("email");
        String telefono = request.getParameter("telefono");
        String password = request.getParameter("password");
        String confirmarPassword = request.getParameter("confirmarPassword");

        if (nombre == null || nombre.isBlank() || email == null || email.isBlank()) {
            request.setAttribute("error", "Nombre y email son obligatorios.");
            request.setAttribute("esAltaAdmin", esAltaAdmin);
            request.getRequestDispatcher("/vistas/usuario/registrarUsuario.jsp")
                    .forward(request, response);
            return;
        }

        boolean esNuevo = (idParam == null || idParam.isBlank());
        if (esNuevo && (password == null || password.isBlank())) {
            request.setAttribute("error", "El password es obligatorio.");
            request.setAttribute("esAltaAdmin", esAltaAdmin);
            request.getRequestDispatcher("/vistas/usuario/registrarUsuario.jsp")
                    .forward(request, response);
            return;
        }
        if (password != null && !password.isBlank() && !password.equals(confirmarPassword)) {
            request.setAttribute("error", "Las contraseñas no coinciden.");
            request.setAttribute("esAltaAdmin", esAltaAdmin);
            request.getRequestDispatcher("/vistas/usuario/registrarUsuario.jsp")
                    .forward(request, response);
            return;
        }

        try {
            if (esNuevo) {
                String rol = esAltaAdmin ? "Admin" : "Cliente";

                Usuario nuevo = new Usuario(nombre.trim(), email.trim(), telefono, password, rol, LocalDate.now());
                usuarioDAO.insertar(nuevo);

                integracionServicio.asegurarPerfilMongo(nuevo.getIdUsuario());

            } else {
                int idAEditar = Integer.parseInt(idParam);
                Usuario objetivo = usuarioDAO.buscarPorId(idAEditar);
                if (objetivo == null) {
                    request.setAttribute("error", "No se encontro el usuario a actualizar.");
                    request.setAttribute("esAltaAdmin", esAltaAdmin);
                    request.getRequestDispatcher("/vistas/usuario/registrarUsuario.jsp")
                            .forward(request, response);
                    return;
                }
                // Un Admin no puede editar los datos personales de un Cliente,
                // solo puede editar otras cuentas Admin.
                if (!objetivo.isAdmin()) {
                    request.setAttribute("error", "No tienes permisos para editar los datos personales de un Cliente.");
                    response.sendRedirect(request.getContextPath() + "/usuarios");
                    return;
                }

                Usuario existente = new Usuario();
                existente.setIdUsuario(idAEditar);
                existente.setNombre(nombre.trim());
                existente.setEmail(email.trim());
                existente.setTelefono(telefono);
                usuarioDAO.actualizar(existente);

                if (password != null && !password.isBlank()) {
                    ((UsuarioDAOImpl) usuarioDAO).cambiarPassword(existente.getIdUsuario(), password);
                }
            }
            response.sendRedirect(request.getContextPath() + "/usuarios");

        } catch (SQLException e) {
            request.setAttribute("error", "Error al guardar el usuario: " + e.getMessage());
            request.setAttribute("esAltaAdmin", esAltaAdmin);
            request.getRequestDispatcher("/vistas/usuario/registrarUsuario.jsp")
                    .forward(request, response);
        }
    }

    private boolean esAdminEnSesion(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        if (session == null) {
            return false;
        }
        Usuario usuario = (Usuario) session.getAttribute("usuario");
        return usuario != null && usuario.isAdmin();
    }

    private void listar(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        try {
            request.setAttribute("usuarios", usuarioDAO.listarTodos());
        } catch (SQLException e) {
            request.setAttribute("error", "Error al listar usuarios: " + e.getMessage());
        }
        RequestDispatcher rd = request.getRequestDispatcher("/vistas/usuario/listaUsuarios.jsp");
        rd.forward(request, response);
    }
}