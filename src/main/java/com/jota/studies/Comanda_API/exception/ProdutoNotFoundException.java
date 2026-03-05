package com.jota.studies.Comanda_API.exception;

public class ProdutoNotFoundException extends RuntimeException {
    public ProdutoNotFoundException(String message) {
        super(message);
    }
    public ProdutoNotFoundException(){super("Produto Não Encontrado");}
}
