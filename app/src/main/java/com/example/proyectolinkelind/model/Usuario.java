package com.example.proyectolinkelind.model;

public class Usuario {
    private String id;
    private String nombre;
    private String apellidos;
    private String titular;
    private String fotoUrl;
    private String correo; // Añadido para compatibilidad con el registro

    // Banderita para saber si ya son amigos
    private boolean esContacto = false;

    // 1. Constructor vacío (Obligatorio para Firebase)
    public Usuario() {
    }

    // 2. Constructor completo (Para cuando tienes todos los datos del perfil)
    public Usuario(String id, String nombre, String apellidos, String titular, String fotoUrl) {
        this.id = id;
        this.nombre = nombre;
        this.apellidos = apellidos;
        this.titular = titular;
        this.fotoUrl = fotoUrl;
    }

    // 3. Constructor simplificado (Para corregir el error en MessagesFragment)
    // Este permite que 'new Usuario("ID", "Nombre", "Correo")' funcione
    public Usuario(String id, String nombre, String correo) {
        this.id = id;
        this.nombre = nombre;
        this.correo = correo;
    }

    // Getters y Setters
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    public String getApellidos() { return apellidos; }
    public void setApellidos(String apellidos) { this.apellidos = apellidos; }

    public String getTitular() { return titular; }
    public void setTitular(String titular) { this.titular = titular; }

    public String getFotoUrl() { return fotoUrl; }
    public void setFotoUrl(String fotoUrl) { this.fotoUrl = fotoUrl; }

    public String getCorreo() { return correo; }
    public void setCorreo(String correo) { this.correo = correo; }

    public boolean isEsContacto() { return esContacto; }
    public void setEsContacto(boolean esContacto) { this.esContacto = esContacto; }
}