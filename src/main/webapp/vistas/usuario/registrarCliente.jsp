<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@taglib prefix="c" uri="jakarta.tags.core" %>
<%@ include file="../compartido/header.jsp" %>

<h2 class="mb-4">Registro de clientes</h2>

<c:if test="${not empty error}"><div class="alert alert-danger">${error}</div></c:if>

<form method="post" action="${pageContext.request.contextPath}/registro" class="col-lg-6">

    <div class="mb-3">
        <label class="form-label">Nombre</label>
        <input type="text" class="form-control" name="nombre" value="${nombre}" required minlength="3">
    </div>
    <div class="mb-3">
        <label class="form-label">Email</label>
        <input type="email" class="form-control" name="email" value="${email}" required>
    </div>
    <div class="mb-3">
        <label class="form-label">Teléfono</label>
        <input type="text" class="form-control" name="telefono" value="${telefono}" required>
    </div>
    <div class="mb-3">
        <label class="form-label">Contraseña</label>
        <input type="password" class="form-control" name="password" required minlength="6">
    </div>
    <div class="mb-3">
        <label class="form-label">Confirmar contraseña</label>
        <input type="password" class="form-control" name="confirmarPassword" required minlength="6">
    </div>

    <button type="submit" class="btn btn-primary">Registrarme</button>
    <a href="${pageContext.request.contextPath}/vistas/login.jsp" class="btn btn-outline-secondary">Cancelar</a>
</form>
<%@ include file="../compartido/footer.jsp" %>