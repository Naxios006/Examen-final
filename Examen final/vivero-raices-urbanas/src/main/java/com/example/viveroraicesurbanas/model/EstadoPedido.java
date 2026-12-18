package com.example.viveroraicesurbanas.model;

public enum     EstadoPedido {
        REGISTRADO("Registrado"),
        EN_PROCESO("En proceso"),
        LISTO("Listo"),
        CERRADO("Cerrado");

        private final String etiqueta;

        EstadoPedido(String etiqueta) {
            this.etiqueta = etiqueta;
        }

        public String getEtiqueta() {
            return etiqueta;
        }

        public static EstadoPedido desdeEtiqueta(String texto) {
            for (EstadoPedido e : values()) {
                if (e.etiqueta.equalsIgnoreCase(texto)) {
                    return e;
                }
            }
            throw new IllegalArgumentException("Estado no válido: " + texto);
        }

        @Override
        public String toString() {
            return etiqueta;
        }
}
