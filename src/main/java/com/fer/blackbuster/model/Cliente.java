package com.fer.blackbuster.model;

public class Cliente {
    private String rut;
    private String nombreCompleto;
    private boolean activo;
    private boolean tieneArriendoActivo;

    public Cliente(String rut, String nombreCompleto, boolean activo) {
        setRut(rut);
        setNombreCompleto(nombreCompleto);
        setActivo(activo);
        this.tieneArriendoActivo = false;
    }

    public String getRut() {
        return rut;
    }

    public void setRut(String rut) {
        if (rut == null || rut.isBlank()) {
            throw new IllegalArgumentException("El RUT no puede estar vacío.");
        }
        this.rut = rut.trim().toUpperCase();
    }

    public String getNombreCompleto() {
        return nombreCompleto;
    }

    public void setNombreCompleto(String nombreCompleto) {
        if (nombreCompleto == null || nombreCompleto.isBlank()) {
            throw new IllegalArgumentException("El nombre completo no puede estar vacío.");
        }
        this.nombreCompleto = nombreCompleto.trim();
    }

    public boolean isActivo() {
        return activo;
    }

    public void setActivo(boolean activo) {
        this.activo = activo;
    }

    public boolean isTieneArriendoActivo() {
        return tieneArriendoActivo;
    }

    public void setTieneArriendoActivo(boolean tieneArriendoActivo) {
        this.tieneArriendoActivo = tieneArriendoActivo;
    }

    public boolean puedeArrendar() {
        return activo && !tieneArriendoActivo;
    }
}

