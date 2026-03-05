package com.jota.studies.Comanda_API.exception;

public class DadosProdutoInvalidosException extends RuntimeException {
    public DadosProdutoInvalidosException(String message) {
        super(message);
    }
    public DadosProdutoInvalidosException() {
        super("Dados Invalidos, Nao foi possivel Atualizar o produto");
    }
}
