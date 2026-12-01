package com.fer.blackbuster.model;
import java.util.Objects;

public abstract class Catalogo implements Arrendable{

    private int id;
    private String titulo;
    private int anioEstreno;
    private int copiasDisponibles;

    protected Catalogo(String titulo, int anioEstreno, int copiasDisponibles) {
        setTitulo(titulo);
        setAnioEstreno(anioEstreno);
        setCopiasDisponibles(copiasDisponibles);
    }

    /** @return identificador (0 si aún no ha sido almacenado). */
    public int getId() {
        return id;
    }

    /** @param id identificador asignado al almacenar el registro (no negativo). */
    public void setId(int id) {
        if (id < 0) {
            throw new IllegalArgumentException("El identificador no puede ser negativo.");
        }
        this.id = id;
    }

    public String getTitulo() {
        return titulo;
    }

    public void setTitulo(String titulo) {
        if (titulo == null || titulo.isBlank()) {
            throw new IllegalArgumentException("El título no puede estar vacío.");
        }
        this.titulo = titulo.trim();
    }

    public int getAnioEstreno() {
        return anioEstreno;
    }

    public void setAnioEstreno(int anioEstreno) {
        if (anioEstreno < 1900 || anioEstreno > 2026) {
            throw new IllegalArgumentException("El año de estreno debe estar entre 1900 y 2026.");
        }
        this.anioEstreno = anioEstreno;
    }

    public int getCopiasDisponibles() {
        return copiasDisponibles;
    }

    public void setCopiasDisponibles(int copiasDisponibles) {
        if (copiasDisponibles < 0) {
            throw new IllegalArgumentException("Las copias disponibles no pueden ser negativas.");
        }
        this.copiasDisponibles = copiasDisponibles;
    }

    /** @return tipo del registro: "Película" o "Videojuego". */
    public abstract String getTipo();

    /** @return costo de arriendo, en pesos. */
    @Override
    public abstract double calcularCostoArriendo();

    @Override
    public boolean estaDisponible() {
        return copiasDisponibles > 0;
    }

    @Override
    public void arrendar() {
        if (!estaDisponible()) {
            throw new IllegalStateException("No hay copias disponibles para arrendar.");
        }
        copiasDisponibles--;
    }

    @Override
    public void devolver() {
        copiasDisponibles++;
    }
}



