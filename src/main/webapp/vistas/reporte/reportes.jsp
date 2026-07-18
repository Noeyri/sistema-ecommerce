<%--
    Document   : reportes
    Created on : 7 jul 2026, 16:50:37
    Author     : fyser
--%>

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

<h4 class="mt-5 mb-1">Base de datos</h4>
<p class="text-muted small">Backup y restauracion completa.</p>

<div class="row g-3">
    <div class="col-md-6">
        <div class="card p-3 h-100">
            <h6>PostgreSQL (SQL)</h6>
            <div class="d-flex flex-wrap gap-2 mb-3">
                <a class="btn btn-outline-primary btn-sm" href="${pageContext.request.contextPath}/backup?tipo=sql">Descargar backup (.sql)</a>
            </div>
            <form class="form-restaurar" data-tipo="sql" data-nombre="PostgreSQL">
                <label class="form-label small">Restaurar desde archivo .sql</label>
                <div class="input-group input-group-sm">
                    <input type="file" name="archivo" accept=".sql" class="form-control" required>
                    <button type="submit" class="btn btn-danger">Restaurar</button>
                </div>
                <div class="progress mt-2 d-none" style="height: 6px;">
                    <div class="progress-bar progress-bar-striped progress-bar-animated" style="width: 100%"></div>
                </div>
                <div class="form-text mensaje-resultado"></div>
            </form>
        </div>
    </div>
    <div class="col-md-6">
        <div class="card p-3 h-100">
            <h6>MongoDB (NoSQL)</h6>
            <div class="d-flex flex-wrap gap-2 mb-3">
                <a class="btn btn-outline-success btn-sm" href="${pageContext.request.contextPath}/backup?tipo=mongo">Descargar backup (.json)</a>
            </div>
            <form class="form-restaurar" data-tipo="mongo" data-nombre="MongoDB">
                <label class="form-label small">Restaurar desde archivo .json</label>
                <div class="input-group input-group-sm">
                    <input type="file" name="archivo" accept=".json,.bson" class="form-control" required>
                    <button type="submit" class="btn btn-danger">Restaurar</button>
                </div>
                <div class="progress mt-2 d-none" style="height: 6px;">
                    <div class="progress-bar progress-bar-striped progress-bar-animated" style="width: 100%"></div>
                </div>
                <div class="form-text mensaje-resultado"></div>
            </form>
        </div>
    </div>
</div>

<script>
    document.querySelectorAll('.form-restaurar').forEach(function (form) {
        form.addEventListener('submit', function (evento) {
            evento.preventDefault();

            var tipo = form.dataset.tipo;
            var nombreBase = form.dataset.nombre;
            var archivo = form.querySelector('input[type="file"]').files[0];
            if (!archivo) {
                return;
            }

            var confirmado = confirm(
                    'Vas a RESTAURAR la base de datos ' + nombreBase + ' desde "' + archivo.name + '".\n\n' +
                    'Esto REEMPLAZA todos los datos actuales de esa base y no se puede deshacer.\n\n' +
                    '¿Deseas continuar?'
                    );
            if (!confirmado) {
                return;
            }

            var barraContenedor = form.querySelector('.progress');
            var barra = form.querySelector('.progress-bar');
            var mensaje = form.querySelector('.mensaje-resultado');
            var boton = form.querySelector('button[type="submit"]');

            barraContenedor.classList.remove('d-none');
            mensaje.textContent = 'Subiendo y restaurando, por favor espera...';
            mensaje.className = 'form-text mensaje-resultado text-muted';
            boton.disabled = true;

            var datos = new FormData();
            datos.append('archivo', archivo);

            var xhr = new XMLHttpRequest();
            xhr.open('POST', '<c:out value="${pageContext.request.contextPath}"/>/backup?tipo=' + tipo, true);

            xhr.upload.onprogress = function (evt) {
                if (evt.lengthComputable) {
                    var porcentaje = Math.round((evt.loaded / evt.total) * 100);
                    barra.style.width = porcentaje + '%';
                }
            };

            xhr.onload = function () {
                barraContenedor.classList.add('d-none');
                boton.disabled = false;
                try {
                    var respuesta = JSON.parse(xhr.responseText);
                    mensaje.textContent = respuesta.mensaje;
                    mensaje.className = 'form-text mensaje-resultado ' + (respuesta.ok ? 'text-success' : 'text-danger');
                } catch (e) {
                    mensaje.textContent = 'Ocurrio un error inesperado al restaurar.';
                    mensaje.className = 'form-text mensaje-resultado text-danger';
                }
            };

            xhr.onerror = function () {
                barraContenedor.classList.add('d-none');
                boton.disabled = false;
                mensaje.textContent = 'No se pudo conectar con el servidor.';
                mensaje.className = 'form-text mensaje-resultado text-danger';
            };

            xhr.send(datos);
        });
    });
</script>

<%@ include file="../compartido/footer.jsp" %>
