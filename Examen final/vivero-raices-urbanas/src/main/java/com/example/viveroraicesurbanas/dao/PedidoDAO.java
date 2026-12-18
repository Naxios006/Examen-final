package com.example.viveroraicesurbanas.dao;

import com.example.viveroraicesurbanas.model.PedidoPlantas;
import java.util.List;
import java.util.Optional;

public interface PedidoDAO {
    boolean guardar(PedidoPlantas pedido);
    List<PedidoPlantas> listarTodos();
    Optional<PedidoPlantas> buscarPorCodigo(String codigo);
    boolean actualizar(PedidoPlantas pedido);
    boolean eliminar(String codigo);
}