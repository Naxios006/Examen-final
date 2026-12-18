package com.example.viveroraicesurbanas.repository;

import com.example.viveroraicesurbanas.dao.CompradorDAO;
import com.example.viveroraicesurbanas.dao.PedidoDAO;
import com.example.viveroraicesurbanas.model.Comprador;
import com.example.viveroraicesurbanas.model.PedidoPlantas;

import java.util.List;
import java.util.Optional;

public class PedidoRepository {
    private final PedidoDAO pedidoDAO;
    private final CompradorDAO compradorDAO;

    // Recibe las INTERFACES, no la clase concreta de MySQL/Oracle
    public PedidoRepository(PedidoDAO pedidoDAO, CompradorDAO compradorDAO) {
        this.pedidoDAO = pedidoDAO;
        this.compradorDAO = compradorDAO;
    }

    public boolean registrarPedido(PedidoPlantas pedido) {
        if (pedidoDAO.buscarPorCodigo(pedido.getCodigo()).isPresent()) {
            throw new IllegalArgumentException("Ya existe un pedido con el código " + pedido.getCodigo());
        }
        return pedidoDAO.guardar(pedido);
    }

    public List<PedidoPlantas> listarPedidos() {
        return pedidoDAO.listarTodos();
    }

    public Optional<PedidoPlantas> buscarPedidoPorCodigo(String codigo) {
        return pedidoDAO.buscarPorCodigo(codigo);
    }

    public boolean actualizarPedido(PedidoPlantas pedido) {
        return pedidoDAO.actualizar(pedido);
    }

    public boolean eliminarPedido(String codigo) {
        return pedidoDAO.eliminar(codigo);
    }

    public boolean registrarComprador(Comprador comprador) {
        if (compradorDAO.buscarPorCodigo(comprador.getCodigo()).isPresent()) {
            throw new IllegalArgumentException("Ya existe un comprador con el código " + comprador.getCodigo());
        }
        return compradorDAO.guardar(comprador);
    }

    public List<Comprador> listarCompradores() {
        return compradorDAO.listarTodos();
    }
}