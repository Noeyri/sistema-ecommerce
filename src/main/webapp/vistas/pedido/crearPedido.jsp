<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@taglib prefix="c" uri="jakarta.tags.core" %>
<%@ include file="../compartido/header.jsp" %>
<h2 class="mb-4">Nuevo pedido</h2>
<c:if test="${not empty error}"><div class="alert alert-danger">${error}</div></c:if>
<form method="post" action="${pageContext.request.contextPath}/pedidos?accion=guardar">
<div class="table-responsive">
<table class="table align-middle">
  <thead><tr><th>Producto</th><th>Precio</th><th>Stock</th><th style="width:140px;">Cantidad</th></tr></thead>
  <tbody>
    <c:forEach var="prod" items="${productos}">
      <tr>
        <td>
          ${prod.nombre}
          <input type="hidden" name="idProducto" value="${prod.idProducto}">
        </td>
        <td>S/ ${prod.precio}</td>
        <td>${prod.stock}</td>
        <td>
          <input type="number" name="cantidad" class="form-control form-control-sm" min="0" max="${prod.stock}" value="0">
        </td>
      </tr>
    </c:forEach>
    <c:if test="${empty productos}">
      <tr><td colspan="4" class="text-center text-muted">No hay productos disponibles.</td></tr>
    </c:if>
  </tbody>
</table>
</div>
<button type="submit" class="btn btn-primary">Registrar pedido</button>
<a href="${pageContext.request.contextPath}/pedidos" class="btn btn-outline-secondary">Cancelar</a>
</form>
<%@ include file="../compartido/footer.jsp" %>