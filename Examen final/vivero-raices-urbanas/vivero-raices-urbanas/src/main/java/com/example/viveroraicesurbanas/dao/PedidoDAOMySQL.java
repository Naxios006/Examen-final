package com.example.viveroraicesurbanas.dao;

import com.example.viveroraicesurbanas.database.Conexion;
import com.example.viveroraicesurbanas.model.*;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class PedidoDAOMySQL implements PedidoDAO {

    private static final String SELECT_BASE =
            "SELECT p.codigo, p.descripcion, p.fecha_registro, p.cantidad, p.estado, p.tipo, " +
                    "p.diametro_maceta, p.luz_requerida, p.especie, p.temporada, " +
                    "c.codigo AS comprador_codigo, c.nombre AS comprador_nombre " +
                    "FROM pedido_plantas p " +
                    "JOIN comprador c ON p.codigo_comprador = c.codigo";

    @Override
    public boolean guardar(PedidoPlantas pedido) {
        String sql = "INSERT INTO pedido_plantas " +
                "(codigo, descripcion, fecha_registro, cantidad, estado, tipo, codigo_comprador, " +
                "diametro_maceta, luz_requerida, especie, temporada) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = Conexion.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, pedido.getCodigo());
            ps.setString(2, pedido.getDescripcion());
            ps.setDate(3, Date.valueOf(pedido.getFechaRegistro()));
            ps.setInt(4, pedido.getCantidad());
            ps.setString(5, pedido.getEstado().getEtiqueta());
            ps.setString(6, pedido.getTipo());
            ps.setString(7, pedido.getComprador().getCodigo());
            cargarCamposEspecificos(ps, pedido, 8);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new RuntimeException("Error al guardar pedido: " + e.getMessage(), e);
        }
    }

    @Override
    public List<PedidoPlantas> listarTodos() {
        List<PedidoPlantas> lista = new ArrayList<>();
        String sql = SELECT_BASE + " ORDER BY p.codigo";
        try (Connection conn = Conexion.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                lista.add(mapearPedido(rs));
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error al listar pedidos: " + e.getMessage(), e);
        }
        return lista;
    }

    @Override
    public Optional<PedidoPlantas> buscarPorCodigo(String codigo) {
        String sql = SELECT_BASE + " WHERE p.codigo = ?";
        try (Connection conn = Conexion.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, codigo);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapearPedido(rs));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error al buscar pedido: " + e.getMessage(), e);
        }
        return Optional.empty();
    }

    @Override
    public boolean actualizar(PedidoPlantas pedido) {
        String sql = "UPDATE pedido_plantas SET descripcion = ?, fecha_registro = ?, cantidad = ?, " +
                "estado = ?, tipo = ?, codigo_comprador = ?, diametro_maceta = ?, luz_requerida = ?, " +
                "especie = ?, temporada = ? WHERE codigo = ?";
        try (Connection conn = Conexion.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, pedido.getDescripcion());
            ps.setDate(2, Date.valueOf(pedido.getFechaRegistro()));
            ps.setInt(3, pedido.getCantidad());
            ps.setString(4, pedido.getEstado().getEtiqueta());
            ps.setString(5, pedido.getTipo());
            ps.setString(6, pedido.getComprador().getCodigo());
            cargarCamposEspecificos(ps, pedido, 7);
            ps.setString(11, pedido.getCodigo());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new RuntimeException("Error al actualizar pedido: " + e.getMessage(), e);
        }
    }

    @Override
    public boolean eliminar(String codigo) {
        String sql = "DELETE FROM pedido_plantas WHERE codigo = ?";
        try (Connection conn = Conexion.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, codigo);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new RuntimeException("Error al eliminar pedido: " + e.getMessage(), e);
        }
    }

    private void cargarCamposEspecificos(PreparedStatement ps, PedidoPlantas pedido, int inicio) throws SQLException {
        if (pedido instanceof PlantaInterior pi) {
            ps.setInt(inicio, pi.getDiametroMaceta());
            ps.setString(inicio + 1, pi.getLuzRequerida());
            ps.setNull(inicio + 2, Types.VARCHAR);
            ps.setNull(inicio + 3, Types.VARCHAR);
        } else if (pedido instanceof PlantinHuerto ph) {
            ps.setNull(inicio, Types.INTEGER);
            ps.setNull(inicio + 1, Types.VARCHAR);
            ps.setString(inicio + 2, ph.getEspecie());
            ps.setString(inicio + 3, ph.getTemporada());
        }
    }

    private PedidoPlantas mapearPedido(ResultSet rs) throws SQLException {
        Comprador comprador = new Comprador(
                rs.getString("comprador_codigo"),
                rs.getString("comprador_nombre")
        );
        String codigo = rs.getString("codigo");
        String descripcion = rs.getString("descripcion");
        LocalDate fecha = rs.getDate("fecha_registro").toLocalDate();
        int cantidad = rs.getInt("cantidad");
        EstadoPedido estado = EstadoPedido.desdeEtiqueta(rs.getString("estado"));
        String tipo = rs.getString("tipo");

        if ("Planta de interior".equals(tipo)) {
            return new PlantaInterior(
                    codigo, descripcion, fecha, cantidad, estado, comprador,
                    rs.getInt("diametro_maceta"),
                    rs.getString("luz_requerida")
            );
        }
        return new PlantinHuerto(
                codigo, descripcion, fecha, cantidad, estado, comprador,
                rs.getString("especie"),
                rs.getString("temporada")
        );
    }
}