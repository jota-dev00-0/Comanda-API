package com.jota.studies.Comanda_API.exception;

public class ProdutoIndisponivelException extends RuntimeException {
    public ProdutoIndisponivelException(String message) {
        super(message);
    }
    public ProdutoIndisponivelException(){
        super("Produto Indisponivel, Impossivel Vender");
    }
}
