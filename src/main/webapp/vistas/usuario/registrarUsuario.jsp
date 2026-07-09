<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@taglib prefix="c" uri="jakarta.tags.core" %>
<%@ include file="../compartido/header.jsp" %>

<c:set var="esEdicion" value="${not empty usuario and usuario.idUsuario > 0}"/>

<h2 class="mb-4">
    <c:choose>
        <c:when test="${esEdicion}">Editar usuario</c:when>
        <c:when test="${esAltaAdmin}">Nuevo Admin</c:when>
        <c:otherwise>Nuevo usuario</c:otherwise>
    </c:choose>
</h2>

<c:if test="${esAltaAdmin}">
    <div class="alert alert-info">
        Estas creando un usuario con rol <strong>Admin</strong>. Solo otro Admin puede hacer esto.
    </div>
</c:if>

<c:if test="${not empty error}"><div class="alert alert-danger">${error}</div></c:if>

    <form method="post"
          action="${pageContext.request.contextPath}/usuarios?accion=${esAltaAdmin ? 'crearAdmin' : 'guardar'}"
    class="col-lg-6">

    <c:if test="${esEdicion}">
        <input type="hidden" name="idUsuario" value="${usuario.idUsuario}">
    </c:if>

    <div class="mb-3">
        <label class="form-label">Nombre</label>
        <input type="text" class="form-control" name="nombre" value="${usuario.nombre}" required>
    </div>
    <div class="mb-3">
        <label class="form-label">Email</label>
        <input type="email" class="form-control" name="email" value="${usuario.email}" required>
    </div>
    <div class="mb-3">
        <label class="form-label">Teléfono</label>
        <input type="text" class="form-control" name="telefono" value="${usuario.telefono}">
    </div>
    <div class="mb-3">
        <label class="form-label">
            Contraseña
            <c:if test="${esEdicion}"><small class="text-muted">(dejar en blanco para no cambiar)</small></c:if>
            </label>
            <input type="password" class="form-control" name="password" <c:if test="${not esEdicion}">required</c:if>>
        </div>
        <div class="mb-3">
            <label class="form-label">Confirmar contraseña</label>
            <input type="password" class="form-control" name="confirmarPassword">
        </div>

        <button type="submit" class="btn btn-primary">Guardar</button>
        <a href="${pageContext.request.contextPath}/usuarios" class="btn btn-outline-secondary">Cancelar</a>
</form>
<%@ include file="../compartido/footer.jsp" %>