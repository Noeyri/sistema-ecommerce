package com.mycompany.sistema.ecommerce.filtro;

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

@WebFilter(filterName = "AuthFilter", urlPatterns = {"/*"})
public class AuthFilter implements Filter {

    private static final String SESSION_ATTR = "usuario";

    private static final String[] RUTAS_PUBLICAS = {
        "/login",
        "/registro",
        "/vistas/login.jsp",
        "/vistas/usuario/registrarCliente.jsp",
        "/index.jsp",
        "/css/",
        "/js/",
        "/img/",
        "/assets/"
    };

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

        if (esRutaPublica(path)) {
            chain.doFilter(request, response);
            return;
        }

        HttpSession session = req.getSession(false);
        boolean autenticado = (session != null && session.getAttribute(SESSION_ATTR) != null);

        if (autenticado) {
            chain.doFilter(request, response);
        } else {
            res.sendRedirect(contextPath + "/vistas/login.jsp");
        }
    }

    private boolean esRutaPublica(String path) {
        for (String publica : RUTAS_PUBLICAS) {
            if (path.equals(publica) || path.startsWith(publica)) {
                return true;
            }
        }
        return path.equals("/") || path.isEmpty();
    }

    @Override
    public void destroy() {
    }
}