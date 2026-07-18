<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@taglib prefix="c" uri="jakarta.tags.core" %>
<%@ include file="../compartido/header.jsp" %>
<c:if test="${not empty error}"><div class="alert alert-danger">${error}</div></c:if>
<c:if test="${param.prefOk == '1'}"><div class="alert alert-success">Preferencias guardadas correctamente.</div></c:if>
<c:if test="${not empty perfil}">
    <c:if test="${sessionScope.usuario.rol == 'Admin'}">
        <div class="d-flex justify-content-end mb-3">
            <a class="btn btn-outline-secondary btn-sm" href="${pageContext.request.contextPath}/exportar?tipo=perfilUsuario&id=${perfil.usuario.idUsuario}">Exportar perfil</a>
        </div>
    </c:if>
    <div class="row g-4 justify-content-center">
        <div class="col-lg-4">
            <div class="card p-3">
                <h4>${perfil.usuario.nombre}</h4>
                <p class="mb-1"><strong>Email:</strong> ${perfil.usuario.email}</p>
                <p class="mb-1"><strong>Teléfono:</strong> ${perfil.usuario.telefono}</p>
                <p class="mb-1"><strong>Usuario desde:</strong> ${perfil.usuario.fechaRegistro}</p>
                <hr>
                <h6>Preferencias</h6>
                <c:choose>
                    <c:when test="${esPropio}">
                        <form method="post" action="${pageContext.request.contextPath}/perfilUsuario?id=${perfil.usuario.idUsuario}">
                            <input type="hidden" name="accion" value="editarPreferencias">
                            <div class="d-flex justify-content-between align-items-center mb-2">
                                <span>Idioma:</span>
                                <select name="idioma" class="form-select form-select-sm w-auto">
                                    <option value="ES" ${perfil.info.preferencias.idioma == 'ES' ? 'selected' : ''}>ES</option>
                                    <option value="EN" ${perfil.info.preferencias.idioma == 'EN' ? 'selected' : ''}>EN</option>
                                    <option value="PT" ${perfil.info.preferencias.idioma == 'PT' ? 'selected' : ''}>PT</option>
                                </select>
                            </div>
                            <c:if test="${perfil.usuario.rol != 'Admin'}">
                                <div class="d-flex justify-content-between align-items-center mb-2">
                                    <span>Método de pago:</span>
                                    <select name="metodoPago" class="form-select form-select-sm w-auto">
                                        <option value="Efectivo" ${perfil.info.preferencias.metodoPago == 'Efectivo' ? 'selected' : ''}>Efectivo</option>
                                        <option value="Tarjeta" ${perfil.info.preferencias.metodoPago == 'Tarjeta' ? 'selected' : ''}>Tarjeta</option>
                                        <option value="Yape" ${perfil.info.preferencias.metodoPago == 'Yape' ? 'selected' : ''}>Yape</option>
                                    </select>
                                </div>
                            </c:if>
                            <div class="d-flex justify-content-between align-items-center mb-3">
                                <span>Notificaciones:</span>
                                <select name="notificaciones" class="form-select form-select-sm w-auto">
                                    <option value="true" ${perfil.info.preferencias.notificaciones ? 'selected' : ''}>Activadas</option>
                                    <option value="false" ${!perfil.info.preferencias.notificaciones ? 'selected' : ''}>Desactivadas</option>
                                </select>
                            </div>
                            <button type="submit" class="btn btn-sm btn-primary">Guardar cambios</button>
                        </form>
                    </c:when>
                    <c:otherwise>
                        <p class="mb-1">Idioma: ${perfil.info.preferencias.idioma}</p>
                        <c:if test="${perfil.usuario.rol != 'Admin'}">
                            <p class="mb-1">Método de pago: ${perfil.info.preferencias.metodoPago}</p>
                        </c:if>
                        <p class="mb-0">Notificaciones: ${perfil.info.preferencias.notificaciones ? 'Activadas' : 'Desactivadas'}</p>
                    </c:otherwise>
                </c:choose>
            </div>
        </div>
        <c:if test="${esPropio}">
            <div class="col-lg-4">
                <div class="card p-3">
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
            </div>
        </c:if>
        <c:if test="${perfil.usuario.rol != 'Admin'}">
            <div class="col-lg-8">
                <div class="card p-3">
                    <h5>Pedidos y comentarios</h5>
                    <c:forEach var="p" items="${perfil.pedidos}">
                        <div class="border rounded p-2 mb-3">
                            <div class="d-flex justify-content-between align-items-center mb-2">
                                <div>
                                    <strong>Pedido #${p.idPedido}</strong>
                                    <span class="text-muted">— ${p.fechaPedido}</span>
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
                                </div>
                                <div>S/ ${p.total}</div>
                            </div>
                            <ul class="list-group mb-2">
                                <c:forEach var="com" items="${comentariosPorPedido[p.idPedido]}">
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
                                <c:if test="${empty comentariosPorPedido[p.idPedido]}">
                                    <li class="list-group-item text-muted">Sin comentarios en este pedido todavía.</li>
                                    </c:if>
                            </ul>
                            <c:if test="${esPropio and sessionScope.usuario.rol != 'Admin'}">
                                <c:choose>
                                    <c:when test="${p.estado == 'ENTREGADO'}">
                                        <form method="post" action="${pageContext.request.contextPath}/perfilUsuario?id=${perfil.usuario.idUsuario}">
                                            <input type="hidden" name="accion" value="comentar">
                                            <input type="hidden" name="idPedido" value="${p.idPedido}">
                                            <div class="input-group input-group-sm">
                                                <input type="text" name="comentario" class="form-control" placeholder="Comentar este pedido..." required>
                                                <button class="btn btn-primary" type="submit">Enviar</button>
                                            </div>
                                        </form>
                                    </c:when>
                                    <c:otherwise>
                                        <small class="text-muted">Podrás comentar este pedido cuando sea marcado como entregado.</small>
                                    </c:otherwise>
                                </c:choose>
                            </c:if>
                        </div>
                    </c:forEach>
                    <c:if test="${empty perfil.pedidos}">
                        <p class="text-muted text-center">Sin pedidos aún.</p>
                    </c:if>
                </div>
            </div>
        </c:if>
    </div>
</c:if>
<%@ include file="../compartido/footer.jsp" %>