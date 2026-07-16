package com.mycompany.sistema.ecommerce.controlador;

import com.mycompany.sistema.ecommerce.dao.UsuarioDAO;
import com.mycompany.sistema.ecommerce.dao.UsuarioDAOImpl;
import com.mycompany.sistema.ecommerce.modelo.Usuario;
import com.mycompany.sistema.ecommerce.modelo.UsuarioInfo;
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

/*
  Perfil integrado del usuario: combina datos relacionales (Usuario +
  Pedidos, PostgreSQL) con datos no estructurados (Comentarios +
  Preferencias, MongoDB) usando IntegracionServicio, que ya hace el join
  por id_usuario entre ambas bases.
 
  Reglas de negocio:
    - Un Cliente solo puede ver y editar (agregar/eliminar comentarios) su
      propio perfil; si intenta ver el de otro usuario, se le redirige a
      su propio perfil.
    - Un Admin puede ver el perfil de cualquier usuario (parametro "id") y
      eliminar cualquier comentario.
    - Cada usuario solo puede eliminar sus propios comentarios; el Admin
      puede eliminar cualquiera.
 
  Rutas:
    GET  /perfilUsuario                         -> perfil del usuario logueado
    GET  /perfilUsuario?id=..                    -> perfil de un usuario especifico (solo Admin)
    POST /perfilUsuario?accion=comentar          -> agrega un comentario
    POST /perfilUsuario?accion=eliminarComentario&idComentario=.. -> elimina un comentario propio (o cualquiera si es Admin)
 
 */
@WebServlet(name = "PerfilUsuarioServlet", urlPatterns = {"/perfilUsuario"})
public class PerfilUsuarioServlet extends HttpServlet {

    private final IntegracionServicio integracionServicio = new IntegracionServicio();
    private final UsuarioDAO usuarioDAO = new UsuarioDAOImpl();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        Usuario usuarioSesion = usuarioEnSesion(request);
        if (usuarioSesion == null) {
            response.sendRedirect(request.getContextPath() + "/vistas/login.jsp");
            return;
        }

        Integer idUsuario = resolverIdUsuario(request, usuarioSesion);
        if (idUsuario == null) {
            response.sendRedirect(request.getContextPath() + "/vistas/login.jsp");
            return;
        }

        try {
            IntegracionServicio.PerfilUsuario perfil = integracionServicio.obtenerPerfilCompleto(idUsuario);

            if (perfil == null) {
                request.setAttribute("error", "No se encontro el usuario solicitado.");
            } else {
                request.setAttribute("perfil", perfil);
                request.setAttribute("esPropio", idUsuario.equals(usuarioSesion.getIdUsuario()));

                java.util.Map<Integer, java.util.List<UsuarioInfo.Comentario>> comentariosPorPedido = new java.util.LinkedHashMap<>();
                for (UsuarioInfo.Comentario c : perfil.getInfo().getComentarios()) {
                    comentariosPorPedido
                            .computeIfAbsent(c.getIdPedido(), k -> new java.util.ArrayList<>())
                            .add(c);
                }
                request.setAttribute("comentariosPorPedido", comentariosPorPedido);
            }
        } catch (SQLException e) {
            request.setAttribute("error", "Error al cargar el perfil: " + e.getMessage());
        }

        RequestDispatcher rd = request.getRequestDispatcher("/vistas/usuario/perfilUsuario.jsp");
        rd.forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        Usuario usuarioSesion = usuarioEnSesion(request);
        if (usuarioSesion == null) {
            response.sendRedirect(request.getContextPath() + "/vistas/login.jsp");
            return;
        }

        Integer idUsuario = resolverIdUsuario(request, usuarioSesion);
        if (idUsuario == null) {
            response.sendRedirect(request.getContextPath() + "/vistas/login.jsp");
            return;
        }

        String accion = request.getParameter("accion");
        if (accion == null) {
            accion = "comentar";
        }

        boolean preferenciasGuardadas = false;

        if ("eliminarComentario".equals(accion)) {
            String idComentario = request.getParameter("idComentario");
            boolean puedeEliminar = usuarioSesion.isAdmin() || idUsuario.equals(usuarioSesion.getIdUsuario());
            if (idComentario != null && !idComentario.isBlank() && puedeEliminar) {
                integracionServicio.eliminarComentario(idUsuario, idComentario);
            }
        } else if ("editarDatos".equals(accion)) {
            // Un usuario (Cliente o Admin) solo puede editar sus propios datos desde aqui.
            if (idUsuario.equals(usuarioSesion.getIdUsuario())) {
                try {
                    String nombre = request.getParameter("nombre");
                    String telefono = request.getParameter("telefono");
                    String password = request.getParameter("password");

                    Usuario actualizado = new Usuario();
                    actualizado.setIdUsuario(idUsuario);
                    actualizado.setNombre((nombre != null && !nombre.isBlank()) ? nombre.trim() : usuarioSesion.getNombre());
                    actualizado.setEmail(usuarioSesion.getEmail());
                    actualizado.setTelefono(telefono);
                    usuarioDAO.actualizar(actualizado);

                    if (password != null && !password.isBlank()) {
                        ((UsuarioDAOImpl) usuarioDAO).cambiarPassword(idUsuario, password);
                    }

                    // Refresca el nombre en sesion para que el menu se actualice al instante.
                    usuarioSesion.setNombre(actualizado.getNombre());
                    usuarioSesion.setTelefono(telefono);
                } catch (SQLException e) {
                    request.setAttribute("error", "Error al actualizar tus datos: " + e.getMessage());
                }
            }
        } else if ("editarPreferencias".equals(accion)) {
            if (idUsuario.equals(usuarioSesion.getIdUsuario())) {
                String idioma = request.getParameter("idioma");
                if (idioma == null || idioma.isBlank()) {
                    idioma = "ES";
                }
                boolean notificaciones = "true".equals(request.getParameter("notificaciones"));
                // El metodo de pago es una preferencia exclusiva del Cliente;
                // un Admin no la gestiona (se envia null y el DAO no la toca).
                String metodoPago = null;
                if (!usuarioSesion.isAdmin()) {
                    metodoPago = request.getParameter("metodoPago");
                    if (metodoPago == null || metodoPago.isBlank()) {
                        metodoPago = "Efectivo";
                    }
                }
                integracionServicio.actualizarPreferencias(idUsuario, idioma, metodoPago, notificaciones);
                preferenciasGuardadas = true;
            }
        } else {
            String comentario = request.getParameter("comentario");
            String idPedidoParam = request.getParameter("idPedido");
            if (comentario != null && !comentario.isBlank()
                    && idPedidoParam != null && !idPedidoParam.isBlank()
                    && idUsuario.equals(usuarioSesion.getIdUsuario())
                    && !usuarioSesion.isAdmin()) {
                try {
                    int idPedido = Integer.parseInt(idPedidoParam);
                    integracionServicio.agregarComentario(idUsuario, idPedido, comentario.trim());
                } catch (NumberFormatException e) {
                    request.setAttribute("error", "Pedido invalido.");
                } catch (SQLException e) {
                    request.setAttribute("error", "Error al agregar el comentario: " + e.getMessage());
                }
            }
        }

        String redirectUrl = request.getContextPath() + "/perfilUsuario?id=" + idUsuario;
        if (preferenciasGuardadas) {
            redirectUrl += "&prefOk=1";
        }
        response.sendRedirect(redirectUrl);
    }

    private Usuario usuarioEnSesion(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        return (session != null) ? (Usuario) session.getAttribute("usuario") : null;
    }

    private Integer resolverIdUsuario(HttpServletRequest request, Usuario usuarioSesion) {
        String idParam = request.getParameter("id");
        if (idParam != null && !idParam.isBlank() && usuarioSesion.isAdmin()) {
            try {
                return Integer.parseInt(idParam);
            } catch (NumberFormatException e) {
                return usuarioSesion.getIdUsuario();
            }
        }
        return usuarioSesion.getIdUsuario();
    }
}