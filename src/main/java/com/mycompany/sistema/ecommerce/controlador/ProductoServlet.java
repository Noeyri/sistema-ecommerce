package com.mycompany.sistema.ecommerce.controlador;

import com.mycompany.sistema.ecommerce.dao.ProductoDAO;
import com.mycompany.sistema.ecommerce.dao.ProductoDAOImpl;
import com.mycompany.sistema.ecommerce.modelo.Producto;
import jakarta.servlet.RequestDispatcher;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.math.BigDecimal;
import java.sql.SQLException;

/*
    CRUD de productos (tabla PostgreSQL "productos").
    Rutas:
      GET  /productos                 -> lista todos los productos
      GET  /productos?accion=nuevo    -> formulario de registro
      GET  /productos?accion=editar&id=.. -> precarga formulario
      POST /productos?accion=guardar  -> inserta o actualiza segun "idProducto"
      GET  /productos?accion=eliminar&id=.. -> elimina producto
  */
@WebServlet(name = "ProductoServlet", urlPatterns = {"/productos"})
public class ProductoServlet extends HttpServlet {

    private final ProductoDAO productoDAO = new ProductoDAOImpl();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String accion = request.getParameter("accion");
        if (accion == null) {
            accion = "listar";
        }

        try {
            switch (accion) {
                case "nuevo":
                    request.getRequestDispatcher("/vistas/producto/registrarProducto.jsp")
                            .forward(request, response);
                    break;

                case "editar":
                    int idEditar = Integer.parseInt(request.getParameter("id"));
                    Producto producto = productoDAO.buscarPorId(idEditar);
                    if (producto == null) {
                        request.setAttribute("error", "No se encontro el producto solicitado.");
                        listar(request, response);
                        return;
                    }
                    request.setAttribute("producto", producto);
                    request.getRequestDispatcher("/vistas/producto/registrarProducto.jsp")
                            .forward(request, response);
                    break;

                case "eliminar":
                    int idEliminar = Integer.parseInt(request.getParameter("id"));
                    try {
                        productoDAO.eliminar(idEliminar);
                    } catch (SQLException e) {
                        boolean esViolacionFk = "23503".equals(e.getSQLState())
                                || (e.getMessage() != null && e.getMessage().contains("violates RESTRICT"));
                        if (esViolacionFk) {
                            // Violacion de FK (ON DELETE RESTRICT): el producto
                            // ya aparece en algun pedido y no se puede borrar
                            // sin perder ese historial de ventas.
                            request.setAttribute("error",
                                    "No se puede eliminar este producto porque ya tiene pedidos "
                                    + "registrados. Si ya no se vende, edítalo y pon el stock en 0 "
                                    + "en vez de eliminarlo.");
                            listar(request, response);
                            return;
                        }
                        throw e;
                    }
                    response.sendRedirect(request.getContextPath() + "/productos");
                    break;

                case "listar":
                default:
                    listar(request, response);
                    break;
            }
        } catch (SQLException e) {
            request.setAttribute("error", "Error de base de datos: " + e.getMessage());
            listar(request, response);
        } catch (NumberFormatException e) {
            request.setAttribute("error", "Id de producto invalido.");
            listar(request, response);
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String idParam = request.getParameter("idProducto");
        String codigo = request.getParameter("codigo");
        String nombre = request.getParameter("nombre");
        String categoria = request.getParameter("categoria");
        String marca = request.getParameter("marca");
        String modelo = request.getParameter("modelo");
        String precioParam = request.getParameter("precio");
        String stockParam = request.getParameter("stock");

        if (codigo == null || codigo.isBlank() || nombre == null || nombre.isBlank()
                || precioParam == null || stockParam == null) {
            request.setAttribute("error", "Codigo, nombre, precio y stock son obligatorios.");
            request.getRequestDispatcher("/vistas/producto/registrarProducto.jsp")
                    .forward(request, response);
            return;
        }

        try {
            BigDecimal precio = new BigDecimal(precioParam.trim());
            int stock = Integer.parseInt(stockParam.trim());

            if (idParam == null || idParam.isBlank()) {
                Producto nuevo = new Producto(codigo.trim(), nombre.trim(),
                        categoria == null ? null : categoria.trim(),
                        marca == null ? null : marca.trim(),
                        modelo == null ? null : modelo.trim(),
                        precio, stock);
                productoDAO.insertar(nuevo);
            } else {
                Producto existente = new Producto();
                existente.setIdProducto(Integer.parseInt(idParam));
                existente.setCodigo(codigo.trim());
                existente.setNombre(nombre.trim());
                existente.setCategoria(categoria == null ? null : categoria.trim());
                existente.setMarca(marca == null ? null : marca.trim());
                existente.setModelo(modelo == null ? null : modelo.trim());
                existente.setPrecio(precio);
                existente.setStock(stock);
                productoDAO.actualizar(existente);
            }
            response.sendRedirect(request.getContextPath() + "/productos");

        } catch (NumberFormatException e) {
            request.setAttribute("error", "Precio o stock invalido.");
            request.getRequestDispatcher("/vistas/producto/registrarProducto.jsp")
                    .forward(request, response);
        } catch (SQLException e) {
            request.setAttribute("error", "Error al guardar el producto: " + e.getMessage());
            request.getRequestDispatcher("/vistas/producto/registrarProducto.jsp")
                    .forward(request, response);
        }
    }

    private void listar(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        try {
            request.setAttribute("productos", productoDAO.listarTodos());
        } catch (SQLException e) {
            request.setAttribute("error", "Error al listar productos: " + e.getMessage());
        }
        RequestDispatcher rd = request.getRequestDispatcher("/vistas/producto/listaProductos.jsp");
        rd.forward(request, response);
    }
}