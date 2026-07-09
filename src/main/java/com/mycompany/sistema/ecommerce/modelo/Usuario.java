package com.mycompany.sistema.ecommerce.modelo;

import java.time.LocalDate;

public class Usuario {

    private int idUsuario;
    private String nombre;
    private String email;
    private String telefono;
    private String password;
    private String rol;
    private LocalDate fechaRegistro;

    public Usuario() {
    }

    public Usuario(int idUsuario, String nombre, String email, String telefono, LocalDate fechaRegistro) {
        this.idUsuario = idUsuario;
        this.nombre = nombre;
        this.email = email;
        this.telefono = telefono;
        this.fechaRegistro = fechaRegistro;
    }

    public Usuario(String nombre, String email, String telefono, LocalDate fechaRegistro) {
        this.nombre = nombre;
        this.email = email;
        this.telefono = telefono;
        this.fechaRegistro = fechaRegistro;
    }

    public Usuario(String nombre, String email, String telefono, String password, LocalDate fechaRegistro) {
        this.nombre = nombre;
        this.email = email;
        this.telefono = telefono;
        this.password = password;
        this.fechaRegistro = fechaRegistro;
    }

    public Usuario(String nombre, String email, String telefono, String password, String rol, LocalDate fechaRegistro) {
        this.nombre = nombre;
        this.email = email;
        this.telefono = telefono;
        this.password = password;
        this.rol = rol;
        this.fechaRegistro = fechaRegistro;
    }

    public int getIdUsuario() { return idUsuario; }
    public void setIdUsuario(int idUsuario) { this.idUsuario = idUsuario; }
    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getTelefono() { return telefono; }
    public void setTelefono(String telefono) { this.telefono = telefono; }
    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }
    public String getRol() { return rol; }
    public void setRol(String rol) { this.rol = rol; }
    public LocalDate getFechaRegistro() { return fechaRegistro; }
    public void setFechaRegistro(LocalDate fechaRegistro) { this.fechaRegistro = fechaRegistro; }

    public boolean isAdmin() {
        return "Admin".equalsIgnoreCase(rol);
    }

    @Override
    public String toString() {
        return "Usuario{idUsuario=" + idUsuario + ", nombre=" + nombre + ", email=" + email + ", rol=" + rol + "}";
    }
}