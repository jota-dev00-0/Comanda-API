package com.jota.studies.Comanda_API.service;

import com.jota.studies.Comanda_API.dto.PedidoDTO;
import com.jota.studies.Comanda_API.entity.Cliente;
import com.jota.studies.Comanda_API.entity.ItemPedido;
import com.jota.studies.Comanda_API.entity.Pedido;
import com.jota.studies.Comanda_API.entity.Produto;
import com.jota.studies.Comanda_API.entity.enumerated.StatusPedido;
import com.jota.studies.Comanda_API.exception.*;
import com.jota.studies.Comanda_API.mapper.PedidoMapper;
import com.jota.studies.Comanda_API.repository.ClienteRepository;
import com.jota.studies.Comanda_API.repository.PedidoRepository;
import com.jota.studies.Comanda_API.repository.ProdutoRepository;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Service
public class PedidoService {

    @Autowired
    private PedidoRepository pedidoRepository;

    @Autowired
    private ProdutoRepository produtoRepository;

    @Autowired
    private ClienteRepository clienteRepository;

    @Autowired
    private PedidoMapper pedidoMapper;

    @Transactional
    public PedidoDTO criarPedido(Long clienteId){
        Cliente cliente = clienteRepository.findById(clienteId)
                .orElseThrow(ClienteNotFoundException::new);

        Pedido pedido = new Pedido();
        pedido.setCliente(cliente);
        pedido.setStatus(StatusPedido.CRIADO);
        pedido.setValorTotal(BigDecimal.ZERO);
        pedido.setData(LocalDateTime.now());

        return pedidoMapper.toDTO(pedidoRepository.save(pedido));
    }

    @Transactional
    public PedidoDTO adicionarItem(Long idPedido, Long idProduto, int quantidade){
        Pedido pedido = pedidoRepository.findById(idPedido).orElseThrow();

        if (
                pedido.getStatus() == StatusPedido.ENVIADO
                || pedido.getStatus() == StatusPedido.ENTREGUE
                || pedido.getStatus() == StatusPedido.CANCELADO
        ){
            throw new RuntimeException("Pedido nao pode ser alterado");
            }else {
                Produto produto = produtoRepository.findById(idProduto).orElseThrow(ProdutoNotFoundException::new);
                if (
                        produto.isAtivo() &&
                        quantidade > 0 &&
                        quantidade <= produto.getEstoque()
                ){
                    ItemPedido itemPedido = new ItemPedido();
                    itemPedido.setPedido(pedido);
                    itemPedido.setProduto(produto);
                    itemPedido.setPrecoUnitario(produto.getPreco());
                    itemPedido.setQuantidade(quantidade);
                    itemPedido.setSubTotal(produto.getPreco().multiply(BigDecimal.valueOf(quantidade)));

                    pedido.getItemPedidos().add(itemPedido);
                    pedido.calcularTotal();
            }else {
                    throw new ProdutoIndisponivelException("Produto invalido para venda");
                }
        }

        return pedidoMapper.toDTO(pedidoRepository.save(pedido));
    }

    @Transactional
    public PedidoDTO pagarPedido(Long idPedido){
        Pedido pedido = pedidoRepository.findById(idPedido).orElseThrow(
                PedidoNotFoundException::new);

        if (pedido.getItemPedidos().isEmpty()){
            throw new PedidoNaoProcessavelException("Pedido Vazio, tente novamente");
        }

        if (pedido.getStatus() != StatusPedido.CRIADO){
            throw new PedidoNaoProcessavelException("Pedido não pode ser pago");
        }

        for (ItemPedido item: pedido.getItemPedidos()){

            Produto produto = item.getProduto();

            if (produto.getEstoque() < item.getQuantidade()){
                throw new ProdutoIndisponivelException("Estoque insuficiente para o produto: " + produto.toString());
            }

            produto.setEstoque( produto.getEstoque() - item.getQuantidade());

        }
        pedido.setStatus(StatusPedido.PAGO);

        return pedidoMapper.toDTO(pedidoRepository.save(pedido));
    }

    @Transactional
    public PedidoDTO cancelar(Long idPedido){
        Pedido pedido = pedidoRepository.findById(idPedido)
                .orElseThrow(PedidoNotFoundException::new);

        if (pedido.getStatus() == StatusPedido.ENTREGUE){
            throw new PedidoNaoProcessavelException("Impossivel cancelar produto entregue");
        }

        if (pedido.getStatus() == StatusPedido.PAGO){
            for (ItemPedido item: pedido.getItemPedidos()){
                Produto produto = item.getProduto();
                produto.setEstoque(produto.getEstoque() + item.getQuantidade());
            }
        }

        pedido.setStatus(StatusPedido.CANCELADO);

        return pedidoMapper.toDTO(pedidoRepository.save(pedido));
    }

    public PedidoDTO buscarPedido(Long id){
        return pedidoMapper.toDTO(pedidoRepository.findById(id).orElseThrow());
    }

    public Page<Pedido> listarPedidos(Long clienteId, Pageable pageable){
        if (!clienteRepository.existsById(clienteId)){
            throw new ClienteNotFoundException();
        }

        return pedidoRepository.findByClienteId(clienteId, pageable);
    }

}