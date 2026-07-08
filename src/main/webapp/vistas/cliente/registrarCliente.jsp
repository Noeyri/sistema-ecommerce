<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@taglib prefix="c" uri="jakarta.tags.core" %>
<%@ include file="../compartido/header.jsp" %>
<h2 class="mb-4">${empty cliente ? 'Nuevo cliente' : 'Editar cliente'}</h2>
<c:if test="${not empty error}"><div class="alert alert-danger">${error}</div></c:if>
<form method="post" action="${pageContext.request.contextPath}/clientes?accion=guardar" class="col-lg-6">
  <c:if test="${not empty cliente}">
    <input type="hidden" name="idCliente" value="${cliente.idCliente}">
  </c:if>
  <div class="mb-3">
    <label class="form-label">Nombre</label>
    <input type="text" class="form-control" name="nombre" value="${cliente.nombre}" required>
  </div>
  <div class="mb-3">
    <label class="form-label">Email</label>
    <input type="email" class="form-control" name="email" value="${cliente.email}" required>
  </div>
  <div class="mb-3">
    <label class="form-label">Teléfono</label>
    <input type="text" class="form-control" name="telefono" value="${cliente.telefono}">
  </div>
  <div class="mb-3">
    <label class="form-label">
      Contraseña
      <c:if test="${not empty cliente}"><small class="text-muted">(dejar en blanco para no cambiar)</small></c:if>
    </label>
    <input type="password" class="form-control" name="password" <c:if test="${empty cliente}">required</c:if>>
  </div>
  <div class="mb-3">
    <label class="form-label">Confirmar contraseña</label>
    <input type="password" class="form-control" name="confirmarPassword">
  </div>
  <button type="submit" class="btn btn-primary">Guardar</button>
  <a href="${pageContext.request.contextPath}/clientes" class="btn btn-outline-secondary">Cancelar</a>
</form>
<%@ include file="../compartido/footer.jsp" %>