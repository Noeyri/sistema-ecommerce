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

<%-- ============================================================
     Dashboard de ventas (estilo Power BI), calculado en vivo
     contra PostgreSQL via /reportes/dashboard (JSON + Chart.js).
     ============================================================ --%>
<div class="d-flex justify-content-between align-items-center mt-5 mb-3">
    <h4 class="mb-0">Dashboard de ventas</h4>
    <span class="badge bg-light text-dark border" id="dash-actualizado">Cargando...</span>
</div>

<div class="row g-3 mb-4" id="dash-kpis">
    <div class="col-6 col-lg-3">
        <div class="card p-3 h-100 border-start border-4 border-primary">
            <small class="text-muted">Ingresos totales</small>
            <h4 class="mb-0" id="kpi-ingresos">S/ 0.00</h4>
        </div>
    </div>
    <div class="col-6 col-lg-3">
        <div class="card p-3 h-100 border-start border-4 border-success">
            <small class="text-muted">Pedidos totales</small>
            <h4 class="mb-0" id="kpi-pedidos">0</h4>
        </div>
    </div>
    <div class="col-6 col-lg-3">
        <div class="card p-3 h-100 border-start border-4 border-info">
            <small class="text-muted">Unidades vendidas</small>
            <h4 class="mb-0" id="kpi-unidades">0</h4>
        </div>
    </div>
    <div class="col-6 col-lg-3">
        <div class="card p-3 h-100 border-start border-4 border-warning">
            <small class="text-muted">Ticket promedio</small>
            <h4 class="mb-0" id="kpi-ticket">S/ 0.00</h4>
        </div>
    </div>
</div>

<div class="row g-3 mb-4">
    <div class="col-lg-7">
        <div class="card p-3 h-100">
            <div class="d-flex justify-content-between align-items-center flex-wrap gap-2 mb-2">
                <h6 class="mb-0">Ventas y pedidos por periodo</h6>
                <div class="btn-group btn-group-sm" role="group" id="grp-periodo">
                    <button type="button" class="btn btn-outline-primary" data-periodo="semana">Semana</button>
                    <button type="button" class="btn btn-outline-primary active" data-periodo="mes">Mes</button>
                    <button type="button" class="btn btn-outline-primary" data-periodo="anio">Año</button>
                </div>
            </div>
            <canvas id="chart-periodo" height="220"></canvas>
        </div>
    </div>
    <div class="col-lg-5">
        <div class="card p-3 h-100">
            <h6 class="mb-2">Ventas por categoria</h6>
            <canvas id="chart-categoria" height="220"></canvas>
        </div>
    </div>
</div>

<div class="row g-3 mb-5">
    <div class="col-lg-7">
        <div class="card p-3 h-100">
            <h6 class="mb-2">Tendencia: top 5 mas vendidos</h6>
            <canvas id="chart-tendencia" height="200"></canvas>
        </div>
    </div>
    <div class="col-lg-5">
        <div class="card p-3 h-100">
            <h6 class="mb-2">Productos sin ventas</h6>
            <div id="lista-sin-ventas" class="small" style="max-height: 260px; overflow-y: auto;">
                <p class="text-muted mb-0">Cargando...</p>
            </div>
        </div>
    </div>
</div>

<script src="https://cdn.jsdelivr.net/npm/chart.js@4.4.4/dist/chart.umd.min.js"></script>
<script>
(function () {
    var CTX_PATH = '<c:out value="${pageContext.request.contextPath}"/>';
    var COLORES = ['#4361ee', '#f72585', '#4cc9f0', '#f8961e', '#43aa8b', '#7209b7', '#ffb703', '#e63946'];

    function formatoMoneda(valor) {
        var n = Number(valor || 0);
        return 'S/ ' + n.toLocaleString('es-PE', { minimumFractionDigits: 2, maximumFractionDigits: 2 });
    }

    function pedirJson(tipo, extra) {
        var url = CTX_PATH + '/reportes/dashboard?tipo=' + tipo + (extra || '');
        return fetch(url).then(function (r) { return r.json(); });
    }

    // ---- KPIs ----
    function cargarResumen() {
        pedirJson('resumen').then(function (d) {
            if (d.error) { return; }
            document.getElementById('kpi-ingresos').textContent = formatoMoneda(d.totalIngresos);
            document.getElementById('kpi-pedidos').textContent = d.totalPedidos;
            document.getElementById('kpi-unidades').textContent = d.totalUnidades;
            document.getElementById('kpi-ticket').textContent = formatoMoneda(d.ticketPromedio);
            document.getElementById('dash-actualizado').textContent =
                    'Actualizado ' + new Date().toLocaleTimeString('es-PE');
        });
    }

    // ---- Grafica combinada: barras (ingresos) + linea (pedidos) ----
    var chartPeriodo = new Chart(document.getElementById('chart-periodo').getContext('2d'), {
        data: {
            labels: [],
            datasets: [
                {
                    type: 'bar',
                    label: 'Ingresos (S/)',
                    data: [],
                    backgroundColor: '#4361ee',
                    borderRadius: 6,
                    yAxisID: 'y'
                },
                {
                    type: 'line',
                    label: 'N° de pedidos',
                    data: [],
                    borderColor: '#f72585',
                    backgroundColor: '#f72585',
                    tension: 0.3,
                    yAxisID: 'y1'
                }
            ]
        },
        options: {
            responsive: true,
            interaction: { mode: 'index', intersect: false },
            scales: {
                y: { position: 'left', beginAtZero: true, title: { display: true, text: 'S/' } },
                y1: { position: 'right', beginAtZero: true, grid: { drawOnChartArea: false }, title: { display: true, text: 'Pedidos' } }
            }
        }
    });

    function cargarPeriodo(periodo) {
        pedirJson('periodo', '&periodo=' + periodo).then(function (d) {
            if (d.error) { return; }
            chartPeriodo.data.labels = d.etiquetas;
            chartPeriodo.data.datasets[0].data = d.ingresos;
            chartPeriodo.data.datasets[1].data = d.pedidos;
            chartPeriodo.update();
        });
    }

    document.querySelectorAll('#grp-periodo button').forEach(function (btn) {
        btn.addEventListener('click', function () {
            document.querySelectorAll('#grp-periodo button').forEach(function (b) { b.classList.remove('active'); });
            btn.classList.add('active');
            cargarPeriodo(btn.dataset.periodo);
        });
    });

    // ---- Dona: ventas por categoria ----
    var chartCategoria = new Chart(document.getElementById('chart-categoria').getContext('2d'), {
        type: 'doughnut',
        data: { labels: [], datasets: [{ data: [], backgroundColor: COLORES }] },
        options: {
            responsive: true,
            plugins: { legend: { position: 'bottom' } }
        }
    });

    function cargarCategoria() {
        pedirJson('categoria').then(function (d) {
            if (d.error) { return; }
            chartCategoria.data.labels = d.etiquetas;
            chartCategoria.data.datasets[0].data = d.ingresos;
            chartCategoria.update();
        });
    }

    // ---- Barras horizontales: tendencia top 5 ----
    var chartTendencia = new Chart(document.getElementById('chart-tendencia').getContext('2d'), {
        type: 'bar',
        data: { labels: [], datasets: [{ label: 'Unidades vendidas', data: [], backgroundColor: COLORES, borderRadius: 6 }] },
        options: {
            indexAxis: 'y',
            responsive: true,
            plugins: { legend: { display: false } },
            scales: { x: { beginAtZero: true } }
        }
    });

    function cargarTendencia() {
        pedirJson('tendencia').then(function (d) {
            if (d.error) { return; }
            chartTendencia.data.labels = d.etiquetas;
            chartTendencia.data.datasets[0].data = d.unidades;
            chartTendencia.update();
            if (!d.etiquetas.length) {
                chartTendencia.data.labels = ['Sin ventas todavia'];
                chartTendencia.data.datasets[0].data = [0];
                chartTendencia.update();
            }
        });
    }

    // ---- Lista: productos sin ventas ----
    function cargarSinVentas() {
        pedirJson('sinventas').then(function (d) {
            if (d.error) { return; }
            var cont = document.getElementById('lista-sin-ventas');
            if (!d.productos.length) {
                cont.innerHTML = '<p class="text-success mb-0">Todos los productos tienen al menos una venta.</p>';
                return;
            }
            var html = '<ul class="list-group list-group-flush">';
            d.productos.forEach(function (p) {
                html += '<li class="list-group-item d-flex justify-content-between align-items-center px-0">'
                        + '<span><strong>' + p.codigo + '</strong> - ' + p.nombre
                        + '<br><small class="text-muted">' + p.categoria + '</small></span>'
                        + '<span class="badge bg-secondary">Stock: ' + p.stock + '</span>'
                        + '</li>';
            });
            html += '</ul>';
            cont.innerHTML = html;
        });
    }

    // Carga inicial
    cargarResumen();
    cargarPeriodo('mes');
    cargarCategoria();
    cargarTendencia();
    cargarSinVentas();
})();
</script>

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