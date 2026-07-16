package com.mycompany.sistema.ecommerce.dao;

import com.mycompany.sistema.ecommerce.modelo.UsuarioInfo;

public interface UsuarioInfoDAO {

    UsuarioInfo buscarPorIdUsuario(int idUsuario);

    void guardar(UsuarioInfo info);

    void agregarComentario(int idUsuario, int idPedido, String texto);

    void eliminarComentario(int idUsuario, String idComentario);

    void eliminarPorIdUsuario(int idUsuario);
    
    void actualizarPreferencias(int idUsuario, String idioma, String metodoPago, boolean notificaciones);
}