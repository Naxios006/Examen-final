package com.example.viveroraicesurbanas.model;


    import java.time.LocalDate;
import java.util.List;

    public class PlantinHuerto extends PedidoPlantas {
        public static final List<String> OPCIONES_ESPECIE = List.of("tomate", "lechuga", "albahaca");
        public static final List<String> OPCIONES_TEMPORADA = List.of("primavera", "verano", "otoño");

        private String especie;
        private String temporada;

        public PlantinHuerto(String codigo, String descripcion, LocalDate fechaRegistro,
                             int cantidad, Comprador comprador,
                             String especie, String temporada) {
            super(codigo, descripcion, fechaRegistro, cantidad, comprador);
            setEspecie(especie);
            setTemporada(temporada);
        }

        public PlantinHuerto(String codigo, String descripcion, LocalDate fechaRegistro,
                             int cantidad, EstadoPedido estado, Comprador comprador,
                             String especie, String temporada) {
            super(codigo, descripcion, fechaRegistro, cantidad, estado, comprador);
            setEspecie(especie);
            setTemporada(temporada);
        }

        @Override
        public String getTipo() {
            return "Plantín de huerto";
        }

        @Override
        public int calcularValor() {
            int base = 1500 * getCantidad();
            if (especie.equals("tomate") || especie.equals("albahaca")) {
                base += 500 * getCantidad();
            }
            return base;
        }

        public String getEspecie() {
            return especie;
        }

        public void setEspecie(String especie) {
            if (especie == null || !OPCIONES_ESPECIE.contains(especie.toLowerCase())) {
                throw new IllegalArgumentException("La especie debe ser: tomate, lechuga o albahaca.");
            }
            this.especie = especie.toLowerCase();
        }

        public String getTemporada() {
            return temporada;
        }

        public void setTemporada(String temporada) {
            if (temporada == null || !OPCIONES_TEMPORADA.contains(temporada.toLowerCase())) {
                throw new IllegalArgumentException("La temporada debe ser: primavera, verano u otoño.");
            }
            this.temporada = temporada.toLowerCase();
        }
}
