<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@taglib prefix="c" uri="jakarta.tags.core" %>
<%@ include file="compartido/header.jsp" %>
<h2 class="mb-4">Bienvenido, ${sessionScope.usuario.nombre}</h2>
<div class="row g-4">
    <c:if test="${sessionScope.usuario.rol == 'Admin'}">
        <div class="col-md-3">
            <a href="${pageContext.request.contextPath}/usuarios" class="dashboard-card text-decoration-none">
                <div class="card h-100 text-center p-4">
                    <div class="dashboard-icon">👥</div>
                    <h5>Usuarios</h5>
                    <p class="text-muted small">Gestionar usuarios registrados</p>
                </div>
            </a>
        </div>
    </c:if>
    <div class="col-md-3">
        <a href="${pageContext.request.contextPath}/productos" class="dashboard-card text-decoration-none">
            <div class="card h-100 text-center p-4">
                <div class="dashboard-icon">📦</div>
                <h5>Productos</h5>
                <p class="text-muted small">Catálogo e inventario</p>
            </div>
        </a>
    </div>
    <c:if test="${sessionScope.usuario.rol != 'Admin'}">
        <div class="col-md-3">
            <a href="${pageContext.request.contextPath}/carrito" class="dashboard-card text-decoration-none">
                <div class="card h-100 text-center p-4">
                    <div class="dashboard-icon">🛒</div>
                    <h5>Carrito</h5>
                    <p class="text-muted small">Revisa y confirma tu compra</p>
                </div>
            </a>
        </div>
    </c:if>
    <div class="col-md-3">
        <a href="${pageContext.request.contextPath}/pedidos" class="dashboard-card text-decoration-none">
            <div class="card h-100 text-center p-4">
                <div class="dashboard-icon">🧾</div>
                <h5>Pedidos</h5>
                <c:choose>
                    <c:when test="${sessionScope.usuario.rol == 'Admin'}">
                        <p class="text-muted small">Confirma y entrega los pedidos</p>
                    </c:when>
                    <c:otherwise>
                        <p class="text-muted small">Historial de tus pedidos</p>
                    </c:otherwise>
                </c:choose>
            </div>
        </a>
    </div>
    <div class="col-md-3">
        <a href="${pageContext.request.contextPath}/perfilUsuario" class="dashboard-card text-decoration-none">
            <div class="card h-100 text-center p-4">
                <div class="dashboard-icon">⭐</div>
                <h5>Mi perfil</h5>
                <p class="text-muted small">Comentarios y preferencias</p>
            </div>
        </a>
    </div>
</div>
<%@ include file="compartido/footer.jsp" %>
