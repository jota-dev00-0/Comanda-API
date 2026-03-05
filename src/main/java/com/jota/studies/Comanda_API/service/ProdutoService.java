package com.jota.studies.Comanda_API.service;

import com.jota.studies.Comanda_API.dto.ProdutoDTO;
import com.jota.studies.Comanda_API.entity.Produto;
import com.jota.studies.Comanda_API.exception.ProdutoIndisponivelException;
import com.jota.studies.Comanda_API.exception.ProdutoNotFoundException;
import com.jota.studies.Comanda_API.mapper.ProdutoMapper;
import com.jota.studies.Comanda_API.repository.ProdutoRepository;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ProdutoService {

    @Autowired
    private ProdutoRepository produtoRepository;

    @Autowired
    private ProdutoMapper produtoMapper;

    @Transactional
    public ProdutoDTO criarProduto(ProdutoDTO produtoDTO){
        Produto produto = produtoMapper.toEntity(produtoDTO);

        if (produto.estoqueVazio(produto.getEstoque()) == true){
            throw new ProdutoIndisponivelException("Estoque vazio, Impossivel vender agora");
        }

        if (produto.isAtivo() == false){
            throw new ProdutoIndisponivelException();
        }

        return produtoMapper.toDTO(produtoRepository.save(produto));
    }

    public List<ProdutoDTO> retornarProduto(){
        return produtoMapper.toDTOList(produtoRepository.findAll());
    }

    @Transactional
    public ProdutoDTO atualizarProduto(Long id, ProdutoDTO produtoAtualizado){
        Produto produto = produtoRepository.findById(id)
                .orElseThrow(() -> new ProdutoNotFoundException());


        produto.setDescricao(produtoAtualizado.getDescricao());
        produto.setPreco(produtoAtualizado.getPreco());
        produto.setEstoque(produtoAtualizado.getEstoque());
        produto.setAtivo(produtoAtualizado.isAtivo());



        return produtoMapper.toDTO(produtoRepository.save(produto));
    }

    @Transactional
    public void removerProduto(Long id){
        if(!produtoRepository.existsById(id)){
            throw new ProdutoNotFoundException();
        }

        produtoRepository.deleteById(id);
    }


}
