package com.mycompany.sistema.ecommerce.filtro;

import com.mycompany.sistema.ecommerce.modelo.Usuario;
import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.FilterConfig;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;

/*
    Reglas de autorizacion por rol a nivel de backend (ademas de lo que ya
    se oculta en las JSP), para que nadie pueda saltarse restricciones
    escribiendo la URL directamente.

     - /usuarios  -> SOLO Admin (crear, editar, eliminar, listar). El Cliente
                     gestiona sus propios datos por /perfilUsuario.
     - /productos -> lectura libre para autenticados; altas/ediciones/bajas
                     (accion=nuevo|editar|eliminar|guardar o POST) solo Admin.
     - /carrito   -> SOLO Cliente (el Admin no puede comprar).
     - /pedidos   -> Cliente: crea (via carrito), ve y elimina sus propios
                     pedidos pendientes. Admin: ve TODOS los pedidos y
                     actualiza su estado (Pendiente -> Procesando ->
                     Entregado); no puede crear ni eliminar pedidos. El
                     detalle fino de que puede hacer cada rol se valida
                     dentro de PedidoServlet.
     - /reportes  -> SOLO Admin (une PostgreSQL + MongoDB de todos los
                     clientes; no es informacion que un Cliente deba ver).
     - /exportar  -> SOLO Admin (descarga de backups/consultas del modulo
                     de Reportes).
     - /backup    -> SOLO Admin (backup y restauracion COMPLETA de las
                     bases de datos; reemplaza todos los datos).
 */
@WebFilter(filterName = "RolFilter", urlPatterns = {"/productos", "/usuarios", "/carrito", "/pedidos", "/reportes", "/reportes/dashboard", "/exportar", "/backup"})
public class RolFilter implements Filter {

    private static final String[] ACCIONES_ESCRITURA_PRODUCTO = {"nuevo", "editar", "eliminar", "guardar"};

    @Override
    public void init(FilterConfig filterConfig) throws ServletException {
    }

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {

        HttpServletRequest req = (HttpServletRequest) request;
        HttpServletResponse res = (HttpServletResponse) response;

        String contextPath = req.getContextPath();
        String uri = req.getRequestURI();
        String path = uri.substring(contextPath.length());
        String accion = req.getParameter("accion");
        String metodo = req.getMethod();

        HttpSession session = req.getSession(false);
        Usuario usuario = (session != null) ? (Usuario) session.getAttribute("usuario") : null;
        boolean esAdmin = usuario != null && usuario.isAdmin();
        boolean esCliente = usuario != null && !usuario.isAdmin();

        if ("/usuarios".equals(path)) {
            // Toda la gestion de usuarios (listar, crear, editar, eliminar) es exclusiva del Admin.
            if (!esAdmin) {
                denegar(res, "Solo un Admin puede gestionar usuarios.");
                return;
            }
        } else if ("/reportes".equals(path) || "/reportes/dashboard".equals(path)) {
            if (!esAdmin) {
                denegar(res, "Solo un Admin puede ver los reportes.");
                return;
            }
        } else if ("/exportar".equals(path)) {
            if (!esAdmin) {
                denegar(res, "Solo un Admin puede exportar los reportes.");
                return;
            }
        } else if ("/backup".equals(path)) {
            if (!esAdmin) {
                denegar(res, "Solo un Admin puede hacer backup o restaurar la base de datos.");
                return;
            }
        } else if ("/productos".equals(path)) {
            boolean requiereAdmin = "POST".equalsIgnoreCase(metodo);
            if (!requiereAdmin && accion != null) {
                for (String a : ACCIONES_ESCRITURA_PRODUCTO) {
                    if (a.equals(accion)) {
                        requiereAdmin = true;
                        break;
                    }
                }
            }
            if (requiereAdmin && !esAdmin) {
                denegar(res, "No tienes permisos para modificar productos. Se requiere rol Admin.");
                return;
            }
        } else if ("/carrito".equals(path)) {
            // Solo el Cliente puede usar el carrito.
            if (!esCliente) {
                denegar(res, "Solo un Cliente puede usar el carrito.");
                return;
            }
        } else if ("/pedidos".equals(path)) {
            // Cliente y Admin pueden entrar; las acciones especificas de
            // cada rol (crear/eliminar vs actualizar estado) se validan
            // dentro de PedidoServlet.
            if (usuario == null) {
                denegar(res, "Debes iniciar sesion para ver los pedidos.");
                return;
            }
        }

        chain.doFilter(request, response);
    }

    private void denegar(HttpServletResponse res, String mensaje) throws IOException {
        res.sendError(HttpServletResponse.SC_FORBIDDEN, mensaje);
    }

    @Override
    public void destroy() {
    }
}