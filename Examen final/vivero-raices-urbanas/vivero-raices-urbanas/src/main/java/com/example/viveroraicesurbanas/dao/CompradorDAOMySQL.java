package com.example.viveroraicesurbanas.dao;

import com.example.viveroraicesurbanas.database.Conexion;
import com.example.viveroraicesurbanas.model.Comprador;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class CompradorDAOMySQL implements CompradorDAO {

    @Override
    public boolean guardar(Comprador comprador) {
        String sql = "INSERT INTO comprador (codigo, nombre) VALUES (?, ?)";
        try (Connection conn = Conexion.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, comprador.getCodigo());
            ps.setString(2, comprador.getNombre());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new RuntimeException("Error al guardar comprador: " + e.getMessage(), e);
        }
    }

    @Override
    public List<Comprador> listarTodos() {
        List<Comprador> lista = new ArrayList<>();
        String sql = "SELECT codigo, nombre FROM comprador ORDER BY nombre";
        try (Connection conn = Conexion.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                lista.add(new Comprador(rs.getString("codigo"), rs.getString("nombre")));
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error al listar compradores: " + e.getMessage(), e);
        }
        return lista;
    }

    @Override
    public Optional<Comprador> buscarPorCodigo(String codigo) {
        String sql = "SELECT codigo, nombre FROM comprador WHERE codigo = ?";
        try (Connection conn = Conexion.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, codigo);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(new Comprador(rs.getString("codigo"), rs.getString("nombre")));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error al buscar comprador: " + e.getMessage(), e);
        }
        return Optional.empty();
    }
}