package com.jota.studies.Comanda_API.service;

import com.jota.studies.Comanda_API.dto.ProdutoDTO;
import com.jota.studies.Comanda_API.entity.Produto;
import com.jota.studies.Comanda_API.exception.ProdutoIndisponivelException;
import com.jota.studies.Comanda_API.exception.ProdutoNotFoundException;
import com.jota.studies.Comanda_API.mapper.ProdutoMapper;
import com.jota.studies.Comanda_API.repository.ProdutoRepository;
import com.sun.source.tree.ModuleTree;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentMatchers;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.verify;


@ExtendWith(MockitoExtension.class)
public class ProdutoServiceTest {

    @Mock
    private ProdutoRepository repository;

    @Mock
    private ProdutoMapper mapper;

    @InjectMocks
    private ProdutoService produtoService;

    @Test
    void deveLancarExcecaoQuandoEstoqueVazio(){
        ProdutoDTO dto = new ProdutoDTO();
        dto.setEstoque(0);
        Produto produto = new Produto();
        produto.setEstoque(0);


        Mockito.when(mapper.toEntity(dto)).thenReturn(produto);

        Assertions.assertThrows(ProdutoIndisponivelException.class, () -> {
            produtoService.criarProduto(dto);
        });
    }

    @Test
    void deveLancarExcecaoQuandoProdutoInativo(){
        ProdutoDTO dto = new ProdutoDTO();
        dto.setEstoque(0);
        Produto produto = new Produto();
        produto.setEstoque(0);
        produto.setAtivo(false);


        Mockito.when(mapper.toEntity(dto)).thenReturn(produto);

        Assertions.assertThrows(ProdutoIndisponivelException.class, () -> {
            produtoService.criarProduto(dto);
        });
    }

    @Test
    void deveCriarProdutoComSucesso(){
        ProdutoDTO dtoEntrada = new ProdutoDTO();
        dtoEntrada.setEstoque(1);

        Produto produto = new Produto();
        produto.setEstoque(1);
        produto.setAtivo(true);

        ProdutoDTO dtoEsperado = new ProdutoDTO();
        dtoEsperado.setEstoque(1);


        Mockito.when(mapper.toEntity(dtoEntrada)).thenReturn(produto);
        Mockito.when(repository.save(produto)).thenReturn(produto);
        Mockito.when(mapper.toDTO(produto)).thenReturn(dtoEsperado);

        ProdutoDTO result = produtoService.criarProduto(dtoEntrada);

        Assertions.assertEquals(1, result.getEstoque());
        verify(mapper).toDTO(produto);
    }

//

    @Test
    void deveLancarExcecaoQuandoProdutoInexistente(){
        ProdutoDTO atualizado = new ProdutoDTO();

        Mockito.when(repository.findById(1L)).thenReturn(Optional.empty());

        Assertions.assertThrows(ProdutoNotFoundException.class, () -> {
            produtoService.atualizarProduto(1L, atualizado);
        });
    }

    @Test
    void deveAtualizarProdutoComSucesso(){
        ProdutoDTO atualizado = new ProdutoDTO();
        atualizado.setEstoque(1);

        Produto produto = new Produto();
        produto.setEstoque(0);

        Mockito.when(repository.findById(1L)).thenReturn(Optional.of(produto));
        Mockito.when(repository.save(produto)).thenReturn(produto);
        Mockito.when(mapper.toDTO(produto)).thenReturn(atualizado);

        ProdutoDTO result = produtoService.atualizarProduto(1L, atualizado);

        Assertions.assertEquals(atualizado.getEstoque(), result.getEstoque());
        Mockito.verify(repository).save(produto);
    }

//

    @Test
    void deveLancarExcecaoCasoProdutoNaoExista(){
        Assertions.assertThrows(ProdutoNotFoundException.class, () -> {
            produtoService.removerProduto(1L);
        });
    }

    @Test
    void deveRemoverProdutoComSucesso(){
        Produto produto = new Produto();
        produto.setId(1L);

        Mockito.when(repository.existsById(1L)).thenReturn(true);

        produtoService.removerProduto(1L);

        Mockito.verify(repository).deleteById(1L);
    }
}
