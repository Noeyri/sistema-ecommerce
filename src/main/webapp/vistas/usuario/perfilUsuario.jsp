<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@taglib prefix="c" uri="jakarta.tags.core" %>
<%@ include file="../compartido/header.jsp" %>
<c:if test="${not empty error}"><div class="alert alert-danger">${error}</div></c:if>
<c:if test="${not empty perfil}">
    <div class="row g-4">
        <div class="col-lg-4">
            <div class="card p-3">
                <h4>${perfil.usuario.nombre}</h4>
                <p class="mb-1"><strong>Email:</strong> ${perfil.usuario.email}</p>
                <p class="mb-1"><strong>Teléfono:</strong> ${perfil.usuario.telefono}</p>
                <p class="mb-1"><strong>Usuario desde:</strong> ${perfil.usuario.fechaRegistro}</p>
                <hr>
                <h6>Preferencias</h6>
                <p class="mb-1">Idioma: ${perfil.info.preferencias.idioma}</p>
                <p class="mb-1">Método de pago: ${perfil.info.preferencias.metodoPago}</p>
                <p class="mb-0">Notificaciones: ${perfil.info.preferencias.notificaciones ? 'Activadas' : 'Desactivadas'}</p>
            </div>
            <c:if test="${esPropio}">
                <div class="card p-3 mt-3">
                    <h6>Editar mis datos</h6>
                    <form method="post" action="${pageContext.request.contextPath}/perfilUsuario?id=${perfil.usuario.idUsuario}">
                        <input type="hidden" name="accion" value="editarDatos">
                        <div class="mb-2">
                            <label class="form-label">Nombre</label>
                            <input type="text" class="form-control form-control-sm" name="nombre" value="${perfil.usuario.nombre}">
                        </div>
                        <div class="mb-2">
                            <label class="form-label">Teléfono</label>
                            <input type="text" class="form-control form-control-sm" name="telefono" value="${perfil.usuario.telefono}">
                        </div>
                        <div class="mb-2">
                            <label class="form-label">Nueva contraseña <small class="text-muted">(dejar en blanco para no cambiar)</small></label>
                            <input type="password" class="form-control form-control-sm" name="password">
                        </div>
                        <button type="submit" class="btn btn-sm btn-primary">Guardar cambios</button>
                    </form>
                </div>
            </c:if>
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
                        <li class="list-group-item d-flex justify-content-between align-items-start">
                            <div>
                                <span>${com.texto}</span>
                                <small class="text-muted d-block">${com.fecha}</small>
                            </div>
                            <c:if test="${esPropio or sessionScope.usuario.rol == 'Admin'}">
                                <form method="post" action="${pageContext.request.contextPath}/perfilUsuario?id=${perfil.usuario.idUsuario}" onsubmit="return confirm('¿Eliminar este comentario?');">
                                    <input type="hidden" name="accion" value="eliminarComentario">
                                    <input type="hidden" name="idComentario" value="${com.id}">
                                    <button type="submit" class="btn btn-sm btn-outline-danger">Eliminar</button>
                                </form>
                            </c:if>
                        </li>
                    </c:forEach>
                    <c:if test="${empty perfil.info.comentarios}">
                        <li class="list-group-item text-muted">Sin comentarios todavía.</li>
                        </c:if>
                </ul>
                <c:if test="${esPropio}">
                    <form method="post" action="${pageContext.request.contextPath}/perfilUsuario?id=${perfil.usuario.idUsuario}">
                        <input type="hidden" name="accion" value="comentar">
                        <div class="input-group">
                            <input type="text" name="comentario" class="form-control" placeholder="Escribe un comentario..." required>
                            <button class="btn btn-primary" type="submit">Enviar</button>
                        </div>
                    </form>
                </c:if>
            </div>
        </div>
    </div>
</c:if>
<%@ include file="../compartido/footer.jsp" %>