<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@taglib prefix="c" uri="jakarta.tags.core" %>
<%@taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<%@ include file="../compartido/header.jsp" %>

<h2 class="mb-1">Reportes</h2>
<p class="text-muted">Consulta integrada usando un <code>id_usuario</code> comun)</p>

<c:if test="${not empty error}"><div class="alert alert-danger">${error}</div></c:if>

<div class="d-flex justify-content-between align-items-center mt-4">
    <h4 class="mb-0">Clientes</h4>
    <div class="btn-group btn-group-sm">
        <a class="btn btn-outline-secondary" href="${pageContext.request.contextPath}/exportar?tipo=clientesSql">Backup SQL</a>
        <a class="btn btn-outline-secondary" href="${pageContext.request.contextPath}/exportar?tipo=clientesMongo">Backup NoSQL</a>
    </div>
</div>
<div class="table-responsive mb-5 mt-2">
    <table class="table table-hover align-middle">
        <thead>
            <tr>
                <th>#</th>
                <th>Nombre</th>
                <th>Rol</th>
                <th class="text-end">Pedidos</th>
                <th class="text-end">Total comprado</th>
                <th class="text-end">Comentarios</th>
                <th>Idioma</th>
                <th>Metodo de pago</th>
            </tr>
        </thead>
        <tbody>
            <c:forEach var="fila" items="${reporteClientes}">
                <tr>
                    <td>${fila.idUsuario}</td>
                    <td>${fila.nombre}</td>
                    <td><span class="badge bg-secondary">${fila.rol}</span></td>
                    <td class="text-end">${fila.cantidadPedidos}</td>
                    <td class="text-end">S/ ${fila.totalComprado}</td>
                    <td class="text-end">${fila.cantidadComentarios}</td>
                    <td>${fila.idioma}</td>
                    <td>${fila.metodoPago}</td>
                </tr>
            </c:forEach>
            <c:if test="${empty reporteClientes}">
                <tr><td colspan="8" class="text-center text-muted">No hay clientes registrados.</td></tr>
            </c:if>
        </tbody>
    </table>
</div>

<div class="d-flex justify-content-between align-items-center flex-wrap gap-2">
    <h4 class="mb-0">Productos</h4>
    <div class="btn-group btn-group-sm">
        <a class="btn btn-outline-secondary" href="${pageContext.request.contextPath}/exportar?tipo=productosSql&vista=${vista}">Exportar SQL</a>
        <a class="btn btn-outline-secondary" href="${pageContext.request.contextPath}/exportar?tipo=productosMongo&vista=${vista}">Exportar NoSQL</a>
    </div>
</div>

<ul class="nav nav-pills my-3">
    <li class="nav-item">
        <a class="nav-link ${vista == 'total' ? 'active' : ''}" href="${pageContext.request.contextPath}/reportes?vista=total">Total</a>
    </li>
    <li class="nav-item">
        <a class="nav-link ${vista == 'mas' ? 'active' : ''}" href="${pageContext.request.contextPath}/reportes?vista=mas">Mas vendidos</a>
    </li>
    <li class="nav-item">
        <a class="nav-link ${vista == 'menos' ? 'active' : ''}" href="${pageContext.request.contextPath}/reportes?vista=menos">Menos vendidos</a>
    </li>
</ul>

<div class="table-responsive">
    <table class="table table-hover align-middle">
        <thead>
            <tr>
                <th>#</th>
                <th>Producto</th>
                <th class="text-end">Unidades vendidas</th>
                <th class="text-end">Ingresos generados</th>
            </tr>
        </thead>
        <tbody>
            <c:forEach var="prod" items="${reporteProductos}">
                <tr>
                    <td>${prod.idProducto}</td>
                    <td>${prod.nombreProducto}</td>
                    <td class="text-end">${prod.cantidad}</td>
                    <td class="text-end">S/ ${prod.subtotal}</td>
                </tr>
            </c:forEach>
            <c:if test="${empty reporteProductos}">
                <tr><td colspan="4" class="text-center text-muted">Aun no hay ventas registradas.</td></tr>
            </c:if>
        </tbody>
    </table>
</div>

<%@ include file="../compartido/footer.jsp" %>