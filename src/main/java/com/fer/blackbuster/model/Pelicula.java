package com.fer.blackbuster.model;


    public class Pelicula implements Arrendable {
        private static final int MAX_COPIAS = 50;
        private static final double COSTO_BASE = 2000.0;
        private static final double RECARGO_ESTRENO = 1000.0;

        private String codigo;
        private String titulo;
        private int anio;
        private int copiasDisponibles;
        private int duracionMinutos;
        private boolean estreno;

        public Pelicula(String codigo, String titulo, int anio, int copiasDisponibles,
                        int duracionMinutos, boolean estreno) {
            setCodigo(codigo);
            setTitulo(titulo);
            setAnio(anio);
            setCopiasDisponibles(copiasDisponibles);
            setDuracionMinutos(duracionMinutos);
            setEstreno(estreno);
        }

        public String getCodigo() {
            return codigo;
        }

        public void setCodigo(String codigo) {
            if (codigo == null || codigo.isBlank()) {
                throw new IllegalArgumentException("El código no puede estar vacío.");
            }
            this.codigo = codigo.trim();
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

        public int getAnio() {
            return anio;
        }

        public void setAnio(int anio) {
            if (anio < 1900 || anio > 2026) {
                throw new IllegalArgumentException("El año debe estar entre 1900 y 2026.");
            }
            this.anio = anio;
        }

        public int getCopiasDisponibles() {
            return copiasDisponibles;
        }

        public void setCopiasDisponibles(int copiasDisponibles) {
            if (copiasDisponibles < 0) {
                throw new IllegalArgumentException("Las copias disponibles no pueden ser negativas.");
            }
            if (copiasDisponibles > MAX_COPIAS) {
                throw new IllegalArgumentException("Una película no puede tener más de " + MAX_COPIAS + " copias.");
            }
            this.copiasDisponibles = copiasDisponibles;
        }

        public int getDuracionMinutos() {
            return duracionMinutos;
        }

        public void setDuracionMinutos(int duracionMinutos) {
            if (duracionMinutos <= 0) {
                throw new IllegalArgumentException("La duración en minutos debe ser mayor que cero.");
            }
            this.duracionMinutos = duracionMinutos;
        }

        public boolean isEstreno() {
            return estreno;
        }

        public void setEstreno(boolean estreno) {
            this.estreno = estreno;
        }

        @Override
        public boolean estaDisponible() {
            return copiasDisponibles > 0;
        }

        @Override
        public void arrendar() {
            if (!estaDisponible()) {
                throw new IllegalStateException("No hay copias disponibles para arrendar.");
            }
            setCopiasDisponibles(copiasDisponibles - 1);
        }

        @Override
        public void devolver() {
            setCopiasDisponibles(copiasDisponibles + 1);
        }

        @Override
        public double calcularCostoArriendo() {
            double costo = COSTO_BASE;
            if (estreno) {
                costo += RECARGO_ESTRENO;
            }
            return costo;
        }
    }



