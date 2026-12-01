package com.fer.blackbuster.model;

public interface Arrendable {

        /**
         * Indica si el ítem cuenta con disponibilidad para ser arrendado.
         */
        boolean estaDisponible();

        /**
         * Registra el arriendo de una copia del ítem.
         */
        void arrendar();

        /**
         * Registra la devolución de una copia del ítem.
         */
        void devolver();

        /**
         * Calcula el costo de arriendo.
         */
        double calcularCostoArriendo();
    }


