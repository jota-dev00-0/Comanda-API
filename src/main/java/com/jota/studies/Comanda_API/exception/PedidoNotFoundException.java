package com.jota.studies.Comanda_API.exception;

public class PedidoNotFoundException extends RuntimeException {
    public PedidoNotFoundException(String message) {
        super(message);
    }
    public PedidoNotFoundException() {
        super("Pedido Não Encontrado ");
    }
}
