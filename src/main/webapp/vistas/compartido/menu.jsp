<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@taglib prefix="c" uri="jakarta.tags.core" %>
<nav class="navbar navbar-expand-lg navbar-dark app-navbar">
    <div class="container">
        <a class="navbar-brand fw-bold" href="${pageContext.request.contextPath}/vistas/menuPrincipal.jsp">🛒 E-commerce</a>
        <button class="navbar-toggler" type="button" data-bs-toggle="collapse" data-bs-target="#navMenu">
            <span class="navbar-toggler-icon"></span>
        </button>
        <div class="collapse navbar-collapse" id="navMenu">
            <ul class="navbar-nav me-auto">
                <c:if test="${sessionScope.usuario.rol == 'Admin'}">
                    <li class="nav-item"><a class="nav-link" href="${pageContext.request.contextPath}/usuarios">Usuarios</a></li>
                    <li class="nav-item"><a class="nav-link" href="${pageContext.request.contextPath}/reportes">Reportes</a></li>
                </c:if>
                <li class="nav-item"><a class="nav-link" href="${pageContext.request.contextPath}/productos">Productos</a></li>
                <c:if test="${sessionScope.usuario.rol != 'Admin'}">
                    <li class="nav-item"><a class="nav-link" href="${pageContext.request.contextPath}/carrito">Carrito</a></li>
                    <li class="nav-item"><a class="nav-link" href="${pageContext.request.contextPath}/pedidos">Pedidos</a></li>
                </c:if>
                <li class="nav-item"><a class="nav-link" href="${pageContext.request.contextPath}/perfilUsuario">Mi perfil</a></li>
            </ul>
            <c:if test="${not empty sessionScope.usuario}">
                <span class="navbar-text text-white me-3">Hola, <strong>${sessionScope.usuario.nombre}</strong></span>
                <a class="btn btn-outline-light btn-sm" href="${pageContext.request.contextPath}/vistas/logout.jsp">Cerrar sesión</a>
            </c:if>
        </div>
    </div>
</nav>