package com.mycompany.sistema.ecommerce.dao;

import com.mycompany.sistema.ecommerce.modelo.UsuarioInfo;

public interface UsuarioInfoDAO {

    UsuarioInfo buscarPorIdUsuario(int idUsuario);

    void guardar(UsuarioInfo info);

    void agregarComentario(int idUsuario, int idPedido, String texto);

    void eliminarComentario(int idUsuario, String idComentario);

    void eliminarPorIdUsuario(int idUsuario);
    
    void actualizarPreferencias(int idUsuario, String idioma, String metodoPago, boolean notificaciones);

    // Documentos CRUDOS de Mongo (sin mapear a UsuarioInfo) para los
    // usuarios cuyo id_usuario esta en la lista dada. Uso EXCLUSIVO del
    // respaldo/backup NoSQL de clientes (ExportServlet), ya que se
    // necesita el JSON tal cual esta guardado, no el objeto Java mapeado.
    java.util.List<org.bson.Document> listarDocumentosPorIds(java.util.List<Integer> idsUsuarios);
}