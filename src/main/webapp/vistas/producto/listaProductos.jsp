<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@taglib prefix="c" uri="jakarta.tags.core" %>
<%@ include file="../compartido/header.jsp" %>
<div class="d-flex justify-content-between align-items-center mb-3">
    <h2>Productos</h2>
    <c:if test="${sessionScope.usuario.rol == 'Admin'}">
        <a href="${pageContext.request.contextPath}/productos?accion=nuevo" class="btn btn-primary">+ Nuevo producto</a>
    </c:if>
</div>
<c:if test="${not empty error}"><div class="alert alert-danger">${error}</div></c:if>
    <div class="table-responsive">
        <table class="table table-hover align-middle">
            <thead><tr><th>Codigo</th><th>Producto</th><th>Categoria</th><th>Marca</th><th>Modelo</th><th>Stock</th><th>Precio (S/.)</th><th>Estado</th><th class="text-end">Acciones</th></tr></thead>
            <tbody>
            <c:forEach var="prod" items="${productos}">
                <tr>
                    <td>${prod.codigo}</td>
                    <td>${prod.nombre}</td>
                    <td>${prod.categoria}</td>
                    <td>${prod.marca}</td>
                    <td>${prod.modelo}</td>
                    <td>${prod.stock}</td>
                    <td>S/ ${prod.precio}</td>
                    <td>
                        <span class="badge ${prod.stock > 0 ? 'bg-success' : 'bg-danger'}">${prod.estado}</span>
                    </td>
                    <td class="text-end">
                        <c:if test="${sessionScope.usuario.rol == 'Admin'}">
                            <a href="${pageContext.request.contextPath}/productos?accion=editar&id=${prod.idProducto}" class="btn btn-sm btn-outline-secondary">Editar</a>
                            <a href="${pageContext.request.contextPath}/productos?accion=eliminar&id=${prod.idProducto}" class="btn btn-sm btn-outline-danger" onclick="return confirm('¿Eliminar este producto?');">Eliminar</a>
                        </c:if>
                        <c:if test="${sessionScope.usuario.rol != 'Admin'}">
                            <form method="post" action="${pageContext.request.contextPath}/carrito?accion=agregar" class="d-inline-flex gap-1">
                                <input type="hidden" name="idProducto" value="${prod.idProducto}">
                                <input type="number" name="cantidad" min="1" max="${prod.stock}" value="1" class="form-control form-control-sm" style="width:70px;" ${prod.stock == 0 ? 'disabled' : ''}>
                                <button type="submit" class="btn btn-sm btn-primary" ${prod.stock == 0 ? 'disabled' : ''}>Agregar al carrito</button>
                            </form>
                        </c:if>
                    </td>
                </tr>
            </c:forEach>
            <c:if test="${empty productos}">
                <tr><td colspan="9" class="text-center text-muted">No hay productos registrados.</td></tr>
            </c:if>
        </tbody>
    </table>
</div>
<%@ include file="../compartido/footer.jsp" %>