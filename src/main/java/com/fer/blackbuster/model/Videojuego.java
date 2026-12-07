package com.fer.blackbuster.model;

public class Videojuego extends Catalogo{

    private static final int MAX_COPIAS = 30;
    private static final double COSTO_BASE = 2500.0;
    private static final double RECARGO_MULTIJUGADOR = 800.0;
    public static final String TIPO = "Videojuego";

    private String codigo;
    private String titulo;
    private int anio;
    private int copiasDisponibles;
    private String plataforma;
    private boolean multijugador;


    public Videojuego(String titulo, int anioEstreno, int copiasDisponibles,
                      String plataforma, boolean multijugador) {
        super(titulo, anioEstreno, copiasDisponibles);
        setPlataforma(plataforma);
        setMultijugador(multijugador);
    }

    public String getPlataforma() {
        return plataforma;
    }

    public void setPlataforma(String plataforma) {
        if (plataforma == null || plataforma.isBlank()) {
            throw new IllegalArgumentException("La plataforma no puede estar vacía.");
        }
        this.plataforma = plataforma.trim();
    }

    public boolean isMultijugador() {
        return multijugador;
    }

    public void setMultijugador(boolean multijugador) {
        this.multijugador = multijugador;
    }

    @Override
    public void setCopiasDisponibles(int copiasDisponibles) {
        if (copiasDisponibles > MAX_COPIAS) {
            throw new IllegalArgumentException("Un videojuego no puede tener más de " + MAX_COPIAS + " copias.");
        }
        super.setCopiasDisponibles(copiasDisponibles);
    }

    @Override
    public String getTipo() {
        return "Videojuego";
    }

    @Override
    public double calcularCostoArriendo() {
        double costo = COSTO_BASE;
        if (multijugador) {
            costo += RECARGO_MULTIJUGADOR;
        }
        return costo;
    }
}