<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@taglib prefix="c" uri="jakarta.tags.core" %>
<%@ include file="../compartido/header.jsp" %>
<div class="d-flex justify-content-between align-items-center mb-3">
    <h2>
        <c:choose>
            <c:when test="${sessionScope.usuario.rol == 'Admin'}">Pedidos de todos los clientes</c:when>
            <c:otherwise>Mis Pedidos</c:otherwise>
        </c:choose>
    </h2>
    <c:if test="${sessionScope.usuario.rol != 'Admin'}">
        <a href="${pageContext.request.contextPath}/productos" class="btn btn-primary">+ Nuevo pedido</a>
    </c:if>
</div>
<c:if test="${not empty error}"><div class="alert alert-danger">${error}</div></c:if>

<c:choose>
    <c:when test="${not empty pedido}">
        <div class="card p-3 mb-4">
            <div class="d-flex justify-content-between align-items-center mb-2">
                <h5 class="mb-0">Detalle del pedido #${pedido.idPedido}</h5>
                <c:choose>
                    <c:when test="${pedido.estado == 'PENDIENTE'}">
                        <span class="badge bg-warning text-dark">Pendiente</span>
                    </c:when>
                    <c:when test="${pedido.estado == 'PROCESANDO'}">
                        <span class="badge bg-info text-dark">Procesando</span>
                    </c:when>
                    <c:when test="${pedido.estado == 'ENTREGADO'}">
                        <span class="badge bg-success">Entregado</span>
                    </c:when>
                </c:choose>
            </div>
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
                <thead><tr><th>#</th><th>Usuario</th><th>Fecha</th><th>Total</th><th>Estado</th><th class="text-end">Acciones</th></tr></thead>
                <tbody>
                    <c:forEach var="p" items="${pedidos}">
                        <tr>
                            <td>${p.idPedido}</td>
                            <td>${p.nombreUsuario}</td>
                            <td>${p.fechaPedido}</td>
                            <td>S/ ${p.total}</td>
                            <td>
                                <c:choose>
                                    <c:when test="${p.estado == 'PENDIENTE'}">
                                        <span class="badge bg-warning text-dark">Pendiente</span>
                                    </c:when>
                                    <c:when test="${p.estado == 'PROCESANDO'}">
                                        <span class="badge bg-info text-dark">Procesando</span>
                                    </c:when>
                                    <c:when test="${p.estado == 'ENTREGADO'}">
                                        <span class="badge bg-success">Entregado</span>
                                    </c:when>
                                </c:choose>
                            </td>
                            <td class="text-end">
                                <a href="${pageContext.request.contextPath}/pedidos?accion=detalle&id=${p.idPedido}" class="btn btn-sm btn-outline-info">Ver</a>

                                <c:if test="${sessionScope.usuario.rol != 'Admin' and p.estado == 'PENDIENTE'}">
                                    <a href="${pageContext.request.contextPath}/pedidos?accion=eliminar&id=${p.idPedido}" class="btn btn-sm btn-outline-danger" onclick="return confirm('¿Eliminar este pedido?');">Eliminar</a>
                                </c:if>

                                <c:if test="${sessionScope.usuario.rol == 'Admin' and p.estado == 'PENDIENTE'}">
                                    <form method="post" action="${pageContext.request.contextPath}/pedidos" class="d-inline">
                                        <input type="hidden" name="accion" value="actualizarEstado">
                                        <input type="hidden" name="id" value="${p.idPedido}">
                                        <input type="hidden" name="nuevoEstado" value="PROCESANDO">
                                        <button type="submit" class="btn btn-sm btn-info text-dark">Marcar en proceso</button>
                                    </form>
                                </c:if>
                                <c:if test="${sessionScope.usuario.rol == 'Admin' and p.estado == 'PROCESANDO'}">
                                    <form method="post" action="${pageContext.request.contextPath}/pedidos" class="d-inline">
                                        <input type="hidden" name="accion" value="actualizarEstado">
                                        <input type="hidden" name="id" value="${p.idPedido}">
                                        <input type="hidden" name="nuevoEstado" value="ENTREGADO">
                                        <button type="submit" class="btn btn-sm btn-success">Marcar entregado</button>
                                    </form>
                                </c:if>
                            </td>
                        </tr>
                    </c:forEach>
                    <c:if test="${empty pedidos}">
                        <tr><td colspan="6" class="text-center text-muted">No hay pedidos registrados.</td></tr>
                    </c:if>
                </tbody>
            </table>
        </div>
    </c:otherwise>
</c:choose>
<%@ include file="../compartido/footer.jsp" %>
