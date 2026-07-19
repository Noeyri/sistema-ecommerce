<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@taglib prefix="c" uri="jakarta.tags.core" %>
<%@ include file="../compartido/header.jsp" %>
<h2 class="mb-4">${empty producto ? 'Nuevo producto' : 'Editar producto'}</h2>
<c:if test="${not empty error}"><div class="alert alert-danger">${error}</div></c:if>
<form method="post" action="${pageContext.request.contextPath}/productos?accion=guardar" class="col-lg-6">
    <c:if test="${not empty producto}">
        <input type="hidden" name="idProducto" value="${producto.idProducto}">
    </c:if>
    <div class="mb-3">
        <label class="form-label">Codigo</label>
        <input type="text" class="form-control" name="codigo" value="${producto.codigo}" required>
    </div>
    <div class="mb-3">
        <label class="form-label">Nombre</label>
        <input type="text" class="form-control" name="nombre" value="${producto.nombre}" required>
    </div>
    <div class="mb-3">
        <label class="form-label">Categoria</label>
        <input type="text" class="form-control" name="categoria" value="${producto.categoria}">
    </div>
    <div class="mb-3">
        <label class="form-label">Marca</label>
        <input type="text" class="form-control" name="marca" value="${producto.marca}">
    </div>
    <div class="mb-3">
        <label class="form-label">Modelo</label>
        <input type="text" class="form-control" name="modelo" value="${producto.modelo}">
    </div>
    <div class="mb-3">
        <label class="form-label">Precio (S/)</label>
        <input type="number" step="0.01" min="0" class="form-control" name="precio" value="${producto.precio}" required>
    </div>
    <div class="mb-3">
        <label class="form-label">Stock</label>
        <input type="number" min="0" class="form-control" name="stock" value="${producto.stock}" required>
    </div>
    <button type="submit" class="btn btn-primary">Guardar</button>
    <a href="${pageContext.request.contextPath}/productos" class="btn btn-outline-secondary">Cancelar</a>
</form>
<%@ include file="../compartido/footer.jsp" %>