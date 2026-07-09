<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@taglib prefix="c" uri="jakarta.tags.core" %>
<%@ include file="../compartido/header.jsp" %>
<div class="d-flex justify-content-between align-items-center mb-3">
    <h2>Mis Pedidos</h2>
    <a href="${pageContext.request.contextPath}/productos" class="btn btn-primary">+ Nuevo pedido</a>
</div>
<c:if test="${not empty error}"><div class="alert alert-danger">${error}</div></c:if>

<c:choose>
    <c:when test="${not empty pedido}">
        <div class="card p-3 mb-4">
            <h5>Detalle del pedido #${pedido.idPedido}</h5>
            <p class="mb-1"><strong>Usuario:</strong> ${pedido.nombreUsuario}</p>
            <p class="mb-1"><strong>Fecha:</strong> ${pedido.fechaPedido}</p>
            <p class="mb-3"><strong>Total:</strong> S/ ${pedido.total}</p>
            <table class="table table-sm">
                <thead><tr><th>Producto</th><th>Cantidad</th><th>Subtotal</th></tr></thead>
                <tbody>
                    <c:forEach var="d" items="${pedido.detalles}">
                        <tr><td>${d.nombreProducto}</td><td>${d.cantidad}</td><td>S/ ${d.subtotal}</td></tr>
                    </c:forEach>
                </tbody>
            </table>
            <a href="${pageContext.request.contextPath}/pedidos" class="btn btn-outline-secondary btn-sm">Volver al listado</a>
        </div>
    </c:when>
    <c:otherwise>
        <div class="table-responsive">
            <table class="table table-hover align-middle">
                <thead><tr><th>#</th><th>Usuario</th><th>Fecha</th><th>Total</th><th class="text-end">Acciones</th></tr></thead>
                <tbody>
                    <c:forEach var="p" items="${pedidos}">
                        <tr>
                            <td>${p.idPedido}</td>
                            <td>${p.nombreUsuario}</td>
                            <td>${p.fechaPedido}</td>
                            <td>S/ ${p.total}</td>
                            <td class="text-end">
                                <a href="${pageContext.request.contextPath}/pedidos?accion=detalle&id=${p.idPedido}" class="btn btn-sm btn-outline-info">Ver</a>
                                <a href="${pageContext.request.contextPath}/pedidos?accion=eliminar&id=${p.idPedido}" class="btn btn-sm btn-outline-danger" onclick="return confirm('¿Eliminar este pedido?');">Eliminar</a>
                            </td>
                        </tr>
                    </c:forEach>
                    <c:if test="${empty pedidos}">
                        <tr><td colspan="5" class="text-center text-muted">No hay pedidos registrados.</td></tr>
                    </c:if>
                </tbody>
            </table>
        </div>
    </c:otherwise>
</c:choose>
<%@ include file="../compartido/footer.jsp" %>