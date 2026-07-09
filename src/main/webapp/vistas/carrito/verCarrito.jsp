<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@taglib prefix="c" uri="jakarta.tags.core" %>
<%@ include file="../compartido/header.jsp" %>
<div class="d-flex justify-content-between align-items-center mb-3">
    <h2>🛒 Carrito</h2>
    <a href="${pageContext.request.contextPath}/productos" class="btn btn-outline-secondary">Seguir comprando</a>
</div>
<c:if test="${not empty error}"><div class="alert alert-danger">${error}</div></c:if>

<div class="table-responsive">
    <table class="table align-middle">
        <thead><tr><th>Producto</th><th>Precio</th><th style="width:160px;">Cantidad</th><th>Subtotal</th><th class="text-end">Acciones</th></tr></thead>
        <tbody>
            <c:forEach var="item" items="${items}">
                <tr>
                    <td>${item.nombreProducto}</td>
                    <td>S/ ${item.precioUnitario}</td>
                    <td>
                        <form method="post" action="${pageContext.request.contextPath}/carrito?accion=actualizar" class="d-flex gap-1">
                            <input type="hidden" name="idProducto" value="${item.idProducto}">
                            <input type="number" name="cantidad" min="0" value="${item.cantidad}" class="form-control form-control-sm">
                            <button type="submit" class="btn btn-sm btn-outline-primary">Actualizar</button>
                        </form>
                    </td>
                    <td>S/ ${item.subtotal}</td>
                    <td class="text-end">
                        <form method="post" action="${pageContext.request.contextPath}/carrito?accion=eliminar" onsubmit="return confirm('¿Quitar este producto del carrito?');">
                            <input type="hidden" name="idProducto" value="${item.idProducto}">
                            <button type="submit" class="btn btn-sm btn-outline-danger">Eliminar</button>
                        </form>
                    </td>
                </tr>
            </c:forEach>
            <c:if test="${empty items}">
                <tr><td colspan="5" class="text-center text-muted">Tu carrito está vacío.</td></tr>
            </c:if>
        </tbody>
    </table>
</div>

<c:if test="${not empty items}">
    <div class="d-flex justify-content-between align-items-center">
        <h5>Total: S/ ${total}</h5>
        <form method="post" action="${pageContext.request.contextPath}/carrito?accion=confirmar" onsubmit="return confirm('¿Confirmar el pedido?');">
            <button type="submit" class="btn btn-success">Confirmar pedido</button>
        </form>
    </div>
</c:if>
<%@ include file="../compartido/footer.jsp" %>
