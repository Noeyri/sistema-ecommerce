<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%
    session.invalidate();
    response.sendRedirect(request.getContextPath() + "/vistas/login.jsp");
%>