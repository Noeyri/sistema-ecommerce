package com.mycompany.sistema.ecommerce.dao;

import com.mycompany.sistema.ecommerce.modelo.ClienteInfo;

public interface ClienteInfoDAO {

    ClienteInfo buscarPorIdCliente(int idCliente);

    void guardar(ClienteInfo info);

    void agregarComentario(int idCliente, String texto);

    void eliminarPorIdCliente(int idCliente);
}