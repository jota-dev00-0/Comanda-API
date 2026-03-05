package com.jota.studies.Comanda_API.exception;

public class PedidoNaoProcessavelException extends RuntimeException {
    public PedidoNaoProcessavelException(String message) {
        super(message);
    }
    public PedidoNaoProcessavelException(){
        super("Pedido Nao pode ser processado, tente novamente");
    }
}
