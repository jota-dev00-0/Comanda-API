package com.jota.studies.Comanda_API.exception;

public class ClienteNotFoundException extends RuntimeException {
    public ClienteNotFoundException(String message) {
        super(message);
    }
    public ClienteNotFoundException(){
      super("Cliente Não Encontrado");
    }
}
