package com.example.viveroraicesurbanas.model;

public class Comprador {
        private String codigo;
        private String nombre;

        public Comprador(String codigo, String nombre) {
            setCodigo(codigo);
            setNombre(nombre);
        }

        public String getCodigo() {
            return codigo;
        }

        public void setCodigo(String codigo) {
            if (codigo == null || codigo.isBlank()) {
                throw new IllegalArgumentException("El código del comprador no puede estar vacío.");
            }
            this.codigo = codigo.trim();
        }

        public String getNombre() {
            return nombre;
        }

        public void setNombre(String nombre) {
            if (nombre == null || nombre.isBlank()) {
                throw new IllegalArgumentException("El nombre del comprador no puede estar vacío.");
            }
            this.nombre = nombre.trim();
        }

        @Override
        public String toString() {
            return nombre + " (" + codigo + ")";
        }

}
