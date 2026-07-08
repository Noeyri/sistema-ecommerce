package com.mycompany.sistema.ecommerce.modelo;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class ClienteInfo {

    private int idCliente;
    private List<Comentario> comentarios = new ArrayList<>();
    private Preferencias preferencias = new Preferencias();

    public ClienteInfo() {
    }

    public ClienteInfo(int idCliente) {
        this.idCliente = idCliente;
    }

    public int getIdCliente() { return idCliente; }
    public void setIdCliente(int idCliente) { this.idCliente = idCliente; }
    public List<Comentario> getComentarios() { return comentarios; }
    public void setComentarios(List<Comentario> comentarios) { this.comentarios = comentarios; }
    public Preferencias getPreferencias() { return preferencias; }
    public void setPreferencias(Preferencias preferencias) { this.preferencias = preferencias; }

    public static class Comentario {
        private String texto;
        private LocalDate fecha;

        public Comentario() {
        }

        public Comentario(String texto, LocalDate fecha) {
            this.texto = texto;
            this.fecha = fecha;
        }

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