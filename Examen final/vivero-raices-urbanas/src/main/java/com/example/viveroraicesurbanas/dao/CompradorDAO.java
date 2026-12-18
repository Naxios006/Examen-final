package com.example.viveroraicesurbanas.dao;

import com.example.viveroraicesurbanas.model.Comprador;
import java.util.List;
import java.util.Optional;

public interface CompradorDAO {
    boolean guardar(Comprador comprador);
    List<Comprador> listarTodos();
    Optional<Comprador> buscarPorCodigo(String codigo);
}