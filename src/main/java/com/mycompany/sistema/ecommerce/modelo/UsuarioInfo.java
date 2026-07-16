package com.mycompany.sistema.ecommerce.modelo;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class UsuarioInfo {

    private int idUsuario;
    private List<Comentario> comentarios = new ArrayList<>();
    private Preferencias preferencias = new Preferencias();

    public UsuarioInfo() {
    }

    public UsuarioInfo(int idUsuario) {
        this.idUsuario = idUsuario;
    }

    public int getIdUsuario() { return idUsuario; }
    public void setIdUsuario(int idUsuario) { this.idUsuario = idUsuario; }
    public List<Comentario> getComentarios() { return comentarios; }
    public void setComentarios(List<Comentario> comentarios) { this.comentarios = comentarios; }
    public Preferencias getPreferencias() { return preferencias; }
    public void setPreferencias(Preferencias preferencias) { this.preferencias = preferencias; }

    public static class Comentario {
        private String id;
        private int idPedido;
        private String texto;
        private LocalDate fecha;

        public Comentario() {
        }

        public Comentario(int idPedido, String texto, LocalDate fecha) {
            this.id = java.util.UUID.randomUUID().toString();
            this.idPedido = idPedido;
            this.texto = texto;
            this.fecha = fecha;
        }

        public Comentario(String id, int idPedido, String texto, LocalDate fecha) {
            this.id = id;
            this.idPedido = idPedido;
            this.texto = texto;
            this.fecha = fecha;
        }

        public String getId() { return id; }
        public void setId(String id) { this.id = id; }
        public int getIdPedido() { return idPedido; }
        public void setIdPedido(int idPedido) { this.idPedido = idPedido; }
        public String getTexto() { return texto; }
        public void setTexto(String texto) { this.texto = texto; }
        public LocalDate getFecha() { return fecha; }
        public void setFecha(LocalDate fecha) { this.fecha = fecha; }
    }

    public static class Preferencias {
        private String idioma;
        private String metodoPago;
        private boolean notificaciones;

        public Preferencias() {
        }

        public Preferencias(String idioma, String metodoPago, boolean notificaciones) {
            this.idioma = idioma;
            this.metodoPago = metodoPago;
            this.notificaciones = notificaciones;
        }

        public String getIdioma() { return idioma; }
        public void setIdioma(String idioma) { this.idioma = idioma; }
        public String getMetodoPago() { return metodoPago; }
        public void setMetodoPago(String metodoPago) { this.metodoPago = metodoPago; }
        public boolean isNotificaciones() { return notificaciones; }
        public void setNotificaciones(boolean notificaciones) { this.notificaciones = notificaciones; }
    }
}