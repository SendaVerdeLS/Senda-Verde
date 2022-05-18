package com.jalgoz.sendaverde.models;

public class Admin {
    /*private String date;
    private String email;
    private String lastName;
    private int level;
    private String name;
    private String pass;
    private int phone;
    private String photo;
    private String role;
    private String UID;*/

    private String nombre;
    private String apellido;
    private String email;
    private String contrasenia;
    private String rol;
    private int celular;
    private int nivel;
    private String foto;
    private String fechaCreacion;
    private String UID;

    public Admin() {
    }

    public Admin(String nombre, String apellido, String email, String contrasenia, String rol,
                 int celular, int nivel, String foto, String fechaCreacion, String UID) {
        this.nombre = nombre;
        this.apellido = apellido;
        this.email = email;
        this.contrasenia = contrasenia;
        this.rol = rol;
        this.celular = celular;
        this.nivel = nivel;
        this.foto = foto;
        this.fechaCreacion = fechaCreacion;
        this.UID = UID;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getApellido() {
        return apellido;
    }

    public void setApellido(String apellido) {
        this.apellido = apellido;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getContrasenia() {
        return contrasenia;
    }

    public void setContrasenia(String contrasenia) {
        this.contrasenia = contrasenia;
    }

    public String getRol() {
        return rol;
    }

    public void setRol(String rol) {
        this.rol = rol;
    }

    public int getCelular() {
        return celular;
    }

    public void setCelular(int celular) {
        this.celular = celular;
    }

    public int getNivel() {
        return nivel;
    }

    public void setNivel(int nivel) {
        this.nivel = nivel;
    }

    public String getFoto() {
        return foto;
    }

    public void setFoto(String foto) {
        this.foto = foto;
    }

    public String getFechaCreacion() {
        return fechaCreacion;
    }

    public void setFechaCreacion(String fechaCreacion) {
        this.fechaCreacion = fechaCreacion;
    }

    public String getUID() {
        return UID;
    }

    public void setUID(String UID) {
        this.UID = UID;
    }
}
