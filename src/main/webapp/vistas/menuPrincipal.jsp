<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@ include file="compartido/header.jsp" %>
<h2 class="mb-4">Bienvenido, ${sessionScope.cliente.nombre}</h2>
<div class="row g-4">
  <div class="col-md-3">
    <a href="${pageContext.request.contextPath}/clientes" class="dashboard-card text-decoration-none">
      <div class="card h-100 text-center p-4">
        <div class="dashboard-icon">👥</div>
        <h5>Clientes</h5>
        <p class="text-muted small">Gestionar clientes registrados</p>
      </div>
    </a>
  </div>
  <div class="col-md-3">
    <a href="${pageContext.request.contextPath}/productos" class="dashboard-card text-decoration-none">
      <div class="card h-100 text-center p-4">
        <div class="dashboard-icon">📦</div>
        <h5>Productos</h5>
        <p class="text-muted small">Catálogo e inventario</p>
      </div>
    </a>
  </div>
  <div class="col-md-3">
    <a href="${pageContext.request.contextPath}/pedidos" class="dashboard-card text-decoration-none">
      <div class="card h-100 text-center p-4">
        <div class="dashboard-icon">🧾</div>
        <h5>Pedidos</h5>
        <p class="text-muted small">Historial y nuevos pedidos</p>
      </div>
    </a>
  </div>
  <div class="col-md-3">
    <a href="${pageContext.request.contextPath}/perfilCliente" class="dashboard-card text-decoration-none">
      <div class="card h-100 text-center p-4">
        <div class="dashboard-icon">⭐</div>
        <h5>Mi perfil</h5>
        <p class="text-muted small">Comentarios y preferencias</p>
      </div>
    </a>
  </div>
</div>
<%@ include file="compartido/footer.jsp" %>