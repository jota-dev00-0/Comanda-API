package com.jota.studies.Comanda_API.controller;

import com.jota.studies.Comanda_API.dto.ProdutoDTO;
import com.jota.studies.Comanda_API.service.ProdutoService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/produtos")
public class ProdutoController {

    @Autowired
    private ProdutoService produtoService;

    @PostMapping
    public ResponseEntity<ProdutoDTO> adicionarProduto(@RequestBody @Valid ProdutoDTO produtoDTO){
        ProdutoDTO newProduto = produtoService.criarProduto(produtoDTO);
        return ResponseEntity.status(HttpStatus.CREATED).body(newProduto);
    }

    @GetMapping
    public ResponseEntity<List<ProdutoDTO>> exibirProdutos (){
        List<ProdutoDTO> produto = produtoService.retornarProduto();
        return ResponseEntity.ok(produto);
    }

    @PutMapping("/{id}")
    public ResponseEntity<ProdutoDTO> atualizarProduto (
            @PathVariable @Valid Long id,
            @RequestBody @Valid ProdutoDTO produtoDTO
    ){
        ProdutoDTO produto = produtoService.atualizarProduto(id, produtoDTO);
        return ResponseEntity.ok(produto);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deletarProduto(@PathVariable Long id){
        produtoService.removerProduto(id);
        return ResponseEntity.noContent().build();
    }


}
