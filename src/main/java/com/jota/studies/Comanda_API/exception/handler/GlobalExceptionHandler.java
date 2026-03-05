package com.jota.studies.Comanda_API.exception.handler;

import com.jota.studies.Comanda_API.exception.*;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

@RestControllerAdvice
public class GlobalExceptionHandler extends ResponseEntityExceptionHandler {

    @ExceptionHandler(ClienteNotFoundException.class)
    public ResponseEntity<RestErrorMessage> ClienteNotFoundHandler(ClienteNotFoundException ex){
        RestErrorMessage mensagemTratada = new RestErrorMessage(HttpStatus.NOT_FOUND, ex.getMessage());
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(mensagemTratada);
    }

    @ExceptionHandler(ProdutoNotFoundException.class)
    public ResponseEntity<RestErrorMessage> ProdutoNotFoundHandler(ProdutoNotFoundException ex){
        RestErrorMessage mensagemTratada = new RestErrorMessage(HttpStatus.NOT_FOUND, ex.getMessage());
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(mensagemTratada);
    }

    @ExceptionHandler(ProdutoIndisponivelException.class)
    public ResponseEntity<RestErrorMessage> ProdutoIndisponiveldHandler(ProdutoIndisponivelException ex){
        RestErrorMessage mensagemTratada = new RestErrorMessage(HttpStatus.CONFLICT, ex.getMessage());
        return ResponseEntity.status(HttpStatus.CONFLICT).body(mensagemTratada);
    }

    @ExceptionHandler(DadosProdutoInvalidosException.class)
    public ResponseEntity<RestErrorMessage> DadosProdutosInvalidosHandler(DadosProdutoInvalidosException ex){
        RestErrorMessage mensagemTratada = new RestErrorMessage(HttpStatus.BAD_REQUEST, ex.getMessage());
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(mensagemTratada);
    }

    @ExceptionHandler(PedidoNotFoundException.class)
    public ResponseEntity<RestErrorMessage> PedidoNotFoundHandler(PedidoNotFoundException ex){
        RestErrorMessage mensagemTratada = new RestErrorMessage(HttpStatus.BAD_REQUEST, ex.getMessage());
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(mensagemTratada);
    }

    @ExceptionHandler(PedidoNaoProcessavelException.class)
    public ResponseEntity<RestErrorMessage> PedidoNaoProcessavelHandler(PedidoNaoProcessavelException ex){
        RestErrorMessage mensagemTratada = new RestErrorMessage(HttpStatus.CONFLICT, ex.getMessage());
        return ResponseEntity.status(HttpStatus.CONFLICT).body(mensagemTratada);
    }
}
