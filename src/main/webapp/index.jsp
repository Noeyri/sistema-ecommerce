<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%
    if (session.getAttribute("cliente") != null) {
        response.sendRedirect(request.getContextPath() + "/vistas/menuPrincipal.jsp");
    } else {
        response.sendRedirect(request.getContextPath() + "/vistas/login.jsp");
    }
%>