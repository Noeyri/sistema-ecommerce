<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@taglib prefix="c" uri="jakarta.tags.core" %>
<%@ include file="../compartido/header.jsp" %>
<c:if test="${not empty error}"><div class="alert alert-danger">${error}</div></c:if>
<c:if test="${not empty perfil}">
<div class="row g-4">
  <div class="col-lg-4">
    <div class="card p-3">
      <h4>${perfil.cliente.nombre}</h4>
      <p class="mb-1"><strong>Email:</strong> ${perfil.cliente.email}</p>
      <p class="mb-1"><strong>Teléfono:</strong> ${perfil.cliente.telefono}</p>
      <p class="mb-1"><strong>Cliente desde:</strong> ${perfil.cliente.fechaRegistro}</p>
      <hr>
      <h6>Preferencias</h6>
      <p class="mb-1">Idioma: ${perfil.info.preferencias.idioma}</p>
      <p class="mb-1">Método de pago: ${perfil.info.preferencias.metodoPago}</p>
      <p class="mb-0">Notificaciones: ${perfil.info.preferencias.notificaciones ? 'Activadas' : 'Desactivadas'}</p>
    </div>
  </div>
  <div class="col-lg-8">
    <div class="card p-3 mb-4">
      <h5>Pedidos</h5>
      <table class="table table-sm">
        <thead><tr><th>#</th><th>Fecha</th><th>Total</th></tr></thead>
        <tbody>
          <c:forEach var="p" items="${perfil.pedidos}">
            <tr><td>${p.idPedido}</td><td>${p.fechaPedido}</td><td>S/ ${p.total}</td></tr>
          </c:forEach>
          <c:if test="${empty perfil.pedidos}"><tr><td colspan="3" class="text-muted text-center">Sin pedidos aún.</td></tr></c:if>
        </tbody>
      </table>
    </div>
    <div class="card p-3">
      <h5>Comentarios</h5>
      <ul class="list-group mb-3">
        <c:forEach var="com" items="${perfil.info.comentarios}">
          <li class="list-group-item">
            <span>${com.texto}</span>
            <small class="text-muted d-block">${com.fecha}</small>
          </li>
        </c:forEach>
        <c:if test="${empty perfil.info.comentarios}">
          <li class="list-group-item text-muted">Sin comentarios todavía.</li>
        </c:if>
      </ul>
      <form method="post" action="${pageContext.request.contextPath}/perfilCliente?id=${perfil.cliente.idCliente}">
        <div class="input-group">
          <input type="text" name="comentario" class="form-control" placeholder="Escribe un comentario..." required>
          <button class="btn btn-primary" type="submit">Enviar</button>
        </div>
      </form>
    </div>
  </div>
</div>
</c:if>
<%@ include file="../compartido/footer.jsp" %>