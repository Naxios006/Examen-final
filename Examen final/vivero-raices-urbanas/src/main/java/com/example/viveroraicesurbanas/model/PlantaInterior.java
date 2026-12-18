package com.example.viveroraicesurbanas.model;


    import java.time.LocalDate;
import java.util.List;

    public class PlantaInterior extends PedidoPlantas {
        public static final List<String> OPCIONES_LUZ = List.of("baja", "media", "alta");

        private int diametroMaceta;
        private String luzRequerida;

        public PlantaInterior(String codigo, String descripcion, LocalDate fechaRegistro,
                              int cantidad, Comprador comprador,
                              int diametroMaceta, String luzRequerida) {
            super(codigo, descripcion, fechaRegistro, cantidad, comprador);
            setDiametroMaceta(diametroMaceta);
            setLuzRequerida(luzRequerida);
        }

        public PlantaInterior(String codigo, String descripcion, LocalDate fechaRegistro,
                              int cantidad, EstadoPedido estado, Comprador comprador,
                              int diametroMaceta, String luzRequerida) {
            super(codigo, descripcion, fechaRegistro, cantidad, estado, comprador);
            setDiametroMaceta(diametroMaceta);
            setLuzRequerida(luzRequerida);
        }

        @Override
        public String getTipo() {
            return "Planta de interior";
        }

        @Override
        public int calcularValor() {
            return (3000 * getCantidad()) + (100 * diametroMaceta);
        }

        public int getDiametroMaceta() {
            return diametroMaceta;
        }

        public void setDiametroMaceta(int diametroMaceta) {
            if (diametroMaceta < 8 || diametroMaceta > 40) {
                throw new IllegalArgumentException("El diámetro de maceta debe estar entre 8 y 40 cm.");
            }
            this.diametroMaceta = diametroMaceta;
        }

        public String getLuzRequerida() {
            return luzRequerida;
        }

        public void setLuzRequerida(String luzRequerida) {
            if (luzRequerida == null || !OPCIONES_LUZ.contains(luzRequerida.toLowerCase())) {
                throw new IllegalArgumentException("La luz requerida debe ser: baja, media o alta.");
            }
            this.luzRequerida = luzRequerida.toLowerCase();
        }
}
