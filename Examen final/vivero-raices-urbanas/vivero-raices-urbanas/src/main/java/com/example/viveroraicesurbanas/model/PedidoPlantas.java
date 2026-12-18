package com.example.viveroraicesurbanas.model;

import java.time.LocalDate;

public abstract class PedidoPlantas implements IValorizable {
    private final String codigo;
    private String descripcion;
    private LocalDate fechaRegistro;
    private int cantidad;
    private EstadoPedido estado;
    private Comprador comprador;


    public PedidoPlantas(String codigo, String descripcion, LocalDate fechaRegistro,
                         int cantidad, Comprador comprador) {
        this(codigo, descripcion, fechaRegistro, cantidad, EstadoPedido.REGISTRADO, comprador);
    }


    public PedidoPlantas(String codigo, String descripcion, LocalDate fechaRegistro,
                         int cantidad, EstadoPedido estado, Comprador comprador) {
        if (codigo == null || !codigo.matches("^VIV-\\d{4}$")) {
            throw new IllegalArgumentException("El código debe tener formato VIV-0001 (prefijo VIV- y 4 dígitos).");
        }
        this.codigo = codigo;
        setDescripcion(descripcion);
        setFechaRegistro(fechaRegistro);
        setCantidad(cantidad);
        setEstado(estado);
        setComprador(comprador);
    }

    public abstract String getTipo();

    public String getCodigo() {
        return codigo;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        if (descripcion == null || descripcion.isBlank()) {
            throw new IllegalArgumentException("La descripción no puede estar vacía.");
        }
        this.descripcion = descripcion.trim();
    }

    public LocalDate getFechaRegistro() {
        return fechaRegistro;
    }

    public void setFechaRegistro(LocalDate fechaRegistro) {
        if (fechaRegistro == null) {
            throw new IllegalArgumentException("La fecha de registro es obligatoria.");
        }
        this.fechaRegistro = fechaRegistro;
    }

    public int getCantidad() {
        return cantidad;
    }

    public void setCantidad(int cantidad) {
        if (cantidad < 1 || cantidad > 100) {
            throw new IllegalArgumentException("La cantidad debe estar entre 1 y 100.");
        }
        this.cantidad = cantidad;
    }

    public EstadoPedido getEstado() {
        return estado;
    }

    public void setEstado(EstadoPedido estado) {
        if (estado == null) {
            throw new IllegalArgumentException("El estado es obligatorio.");
        }
        this.estado = estado;
    }

    public Comprador getComprador() {
        return comprador;
    }

    public void setComprador(Comprador comprador) {
        if (comprador == null) {
            throw new IllegalArgumentException("Debe asociar un comprador al pedido.");
        }
        this.comprador = comprador;
    }
}
