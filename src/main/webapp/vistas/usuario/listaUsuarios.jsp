<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@taglib prefix="c" uri="jakarta.tags.core" %>
<%@ include file="../compartido/header.jsp" %>
<div class="d-flex justify-content-between align-items-center mb-3">
    <h2>Usuarios</h2>
    <div>
        <c:if test="${sessionScope.usuario.rol == 'Admin'}">
            <a href="${pageContext.request.contextPath}/usuarios?accion=nuevo" class="btn btn-primary me-2">+ Nuevo Cliente</a>
            <a href="${pageContext.request.contextPath}/usuarios?accion=crearAdmin" class="btn btn-dark">+ Nuevo Admin</a>
        </c:if>
    </div>
</div>
<c:if test="${not empty error}"><div class="alert alert-danger">${error}</div></c:if>
    <div class="table-responsive">
        <table class="table table-hover align-middle">
            <thead><tr><th>#</th><th>Nombre</th><th>Email</th><th>Teléfono</th><th>Rol</th><th>Registro</th><th class="text-end">Acciones</th></tr></thead>
            <tbody>
            <c:forEach var="cli" items="${usuarios}">
                <tr>
                    <td>${cli.idUsuario}</td>
                    <td>${cli.nombre}</td>
                    <td>${cli.email}</td>
                    <td>${cli.telefono}</td>
                    <td>
                        <span class="badge ${cli.rol == 'Admin' ? 'bg-dark' : 'bg-secondary'}">${cli.rol}</span>
                    </td>
                    <td>${cli.fechaRegistro}</td>
                    <td class="text-end">
                        <a href="${pageContext.request.contextPath}/perfilUsuario?id=${cli.idUsuario}" class="btn btn-sm btn-outline-info">Perfil</a>
                        <c:if test="${cli.rol == 'Admin'}">
                            <a href="${pageContext.request.contextPath}/usuarios?accion=editar&id=${cli.idUsuario}" class="btn btn-sm btn-outline-secondary">Editar</a>
                        </c:if>
                        <a href="${pageContext.request.contextPath}/usuarios?accion=eliminar&id=${cli.idUsuario}" class="btn btn-sm btn-outline-danger" onclick="return confirm('¿Eliminar este usuario?');">Eliminar</a>
                    </td>
                </tr>
            </c:forEach>
            <c:if test="${empty usuarios}">
                <tr><td colspan="7" class="text-center text-muted">No hay usuarios registrados.</td></tr>
            </c:if>
        </tbody>
    </table>
</div>
<%@ include file="../compartido/footer.jsp" %>