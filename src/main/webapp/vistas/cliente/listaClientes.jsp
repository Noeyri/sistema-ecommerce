<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@taglib prefix="c" uri="jakarta.tags.core" %>
<%@ include file="../compartido/header.jsp" %>
<div class="d-flex justify-content-between align-items-center mb-3">
  <h2>Clientes</h2>
  <a href="${pageContext.request.contextPath}/clientes?accion=nuevo" class="btn btn-primary">+ Nuevo cliente</a>
</div>
<c:if test="${not empty error}"><div class="alert alert-danger">${error}</div></c:if>
<div class="table-responsive">
<table class="table table-hover align-middle">
  <thead><tr><th>#</th><th>Nombre</th><th>Email</th><th>Teléfono</th><th>Registro</th><th class="text-end">Acciones</th></tr></thead>
  <tbody>
    <c:forEach var="cli" items="${clientes}">
      <tr>
        <td>${cli.idCliente}</td>
        <td>${cli.nombre}</td>
        <td>${cli.email}</td>
        <td>${cli.telefono}</td>
        <td>${cli.fechaRegistro}</td>
        <td class="text-end">
          <a href="${pageContext.request.contextPath}/perfilCliente?id=${cli.idCliente}" class="btn btn-sm btn-outline-info">Perfil</a>
          <a href="${pageContext.request.contextPath}/clientes?accion=editar&id=${cli.idCliente}" class="btn btn-sm btn-outline-secondary">Editar</a>
          <a href="${pageContext.request.contextPath}/clientes?accion=eliminar&id=${cli.idCliente}" class="btn btn-sm btn-outline-danger" onclick="return confirm('¿Eliminar este cliente?');">Eliminar</a>
        </td>
      </tr>
    </c:forEach>
    <c:if test="${empty clientes}">
      <tr><td colspan="6" class="text-center text-muted">No hay clientes registrados.</td></tr>
    </c:if>
  </tbody>
</table>
</div>
<%@ include file="../compartido/footer.jsp" %>