package com.jalgoz.sendaverde.models;

import java.io.Serializable;

public class Species implements Serializable {
    private String idEspecie;
    private String codigoQR;
    private String nombre;
    private String especie;
    private String nombreCientifico;
    private String tamanio;
    private String comida;
    private String periodoGestacion;
    private String amezana;
    private String estadoConservacion;
    private String historia;
    private String datosCuriosos;
    private String fechaCreacion;
    private String ordenAlimenticio;
    private String sexo;
    private String imagen;
    private int edad;
    private int vistas;
    private String expectativaVida;
    private int ubicacion;
    private boolean habilitado;
    private String tipoDato;

    public Species() {
    }

    public Species(String idEspecie, String codigoQR, String nombre, String especie, String nombreCientifico, String tamanio, String comida,
                   String periodoGestacion, String amezana, String estadoConservacion, String historia, String datosCuriosos, String fechaCreacion,
                   String ordenAlimenticio, String sexo, String imagen, int edad, int vistas, String expectativaVida, int ubicacion, boolean habilitado,
                   String tipoDato) {
        this.idEspecie = idEspecie;
        this.codigoQR = codigoQR;
        this.nombre = nombre;
        this.especie = especie;
        this.nombreCientifico = nombreCientifico;
        this.tamanio = tamanio;
        this.comida = comida;
        this.periodoGestacion = periodoGestacion;
        this.amezana = amezana;
        this.estadoConservacion = estadoConservacion;
        this.historia = historia;
        this.datosCuriosos = datosCuriosos;
        this.fechaCreacion = fechaCreacion;
        this.ordenAlimenticio = ordenAlimenticio;
        this.sexo = sexo;
        this.imagen = imagen;
        this.edad = edad;
        this.vistas = vistas;
        this.expectativaVida = expectativaVida;
        this.ubicacion = ubicacion;
        this.habilitado = habilitado;
        this.tipoDato = tipoDato;
    }

    public String getIdEspecie() {
        return idEspecie;
    }

    public void setIdEspecie(String idEspecie) {
        this.idEspecie = idEspecie;
    }

    public String getCodigoQR() {
        return codigoQR;
    }

    public void setCodigoQR(String codigoQR) {
        this.codigoQR = codigoQR;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getEspecie() {
        return especie;
    }

    public void setEspecie(String especie) {
        this.especie = especie;
    }

    public String getNombreCientifico() {
        return nombreCientifico;
    }

    public void setNombreCientifico(String nombreCientifico) {
        this.nombreCientifico = nombreCientifico;
    }

    public String getTamanio() {
        return tamanio;
    }

    public void setTamanio(String tamanio) {
        this.tamanio = tamanio;
    }

    public String getComida() {
        return comida;
    }

    public void setComida(String comida) {
        this.comida = comida;
    }

    public String getPeriodoGestacion() {
        return periodoGestacion;
    }

    public void setPeriodoGestacion(String periodoGestacion) {
        this.periodoGestacion = periodoGestacion;
    }

    public String getAmezana() {
        return amezana;
    }

    public void setAmezana(String amezana) {
        this.amezana = amezana;
    }

    public String getEstadoConservacion() {
        return estadoConservacion;
    }

    public void setEstadoConservacion(String estadoConservacion) {
        this.estadoConservacion = estadoConservacion;
    }

    public String getHistoria() {
        return historia;
    }

    public void setHistoria(String historia) {
        this.historia = historia;
    }

    public String getDatosCuriosos() {
        return datosCuriosos;
    }

    public void setDatosCuriosos(String datosCuriosos) {
        this.datosCuriosos = datosCuriosos;
    }

    public String getFechaCreacion() {
        return fechaCreacion;
    }

    public void setFechaCreacion(String fechaCreacion) {
        this.fechaCreacion = fechaCreacion;
    }

    public String getOrdenAlimenticio() {
        return ordenAlimenticio;
    }

    public void setOrdenAlimenticio(String ordenAlimenticio) {
        this.ordenAlimenticio = ordenAlimenticio;
    }

    public String getSexo() {
        return sexo;
    }

    public void setSexo(String sexo) {
        this.sexo = sexo;
    }

    public String getImagen() {
        return imagen;
    }

    public void setImagen(String imagen) {
        this.imagen = imagen;
    }

    public int getEdad() {
        return edad;
    }

    public void setEdad(int edad) {
        this.edad = edad;
    }

    public int getVistas() {
        return vistas;
    }

    public void setVistas(int vistas) {
        this.vistas = vistas;
    }

    public String getExpectativaVida() {
        return expectativaVida;
    }

    public void setExpectativaVida(String expectativaVida) {
        this.expectativaVida = expectativaVida;
    }

    public int getUbicacion() {
        return ubicacion;
    }

    public void setUbicacion(int ubicacion) {
        this.ubicacion = ubicacion;
    }

    public boolean isHabilitado() {
        return habilitado;
    }

    public void setHabilitado(boolean habilitado) {
        this.habilitado = habilitado;
    }

    public String getTipoDato() {
        return tipoDato;
    }

    public void setTipoDato(String tipoDato) {
        this.tipoDato = tipoDato;
    }
}
