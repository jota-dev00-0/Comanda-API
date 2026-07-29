package com.jota.studies.Comanda_API.service;

import ch.qos.logback.core.net.server.Client;
import com.jota.studies.Comanda_API.dto.PedidoDTO;
import com.jota.studies.Comanda_API.dto.ProdutoDTO;
import com.jota.studies.Comanda_API.entity.Cliente;
import com.jota.studies.Comanda_API.entity.ItemPedido;
import com.jota.studies.Comanda_API.entity.Pedido;
import com.jota.studies.Comanda_API.entity.Produto;
import com.jota.studies.Comanda_API.entity.enumerated.StatusPedido;
import com.jota.studies.Comanda_API.exception.ClienteNotFoundException;
import com.jota.studies.Comanda_API.exception.PedidoNaoProcessavelException;
import com.jota.studies.Comanda_API.exception.ProdutoIndisponivelException;
import com.jota.studies.Comanda_API.exception.ProdutoNotFoundException;
import com.jota.studies.Comanda_API.mapper.PedidoMapper;
import com.jota.studies.Comanda_API.repository.ClienteRepository;
import com.jota.studies.Comanda_API.repository.PedidoRepository;
import com.jota.studies.Comanda_API.repository.ProdutoRepository;
import org.checkerframework.common.initializedfields.qual.EnsuresInitializedFields;
import org.junit.Assert;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentMatchers;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.mock.http.client.MockClientHttpRequest;

import java.awt.print.PageFormat;
import java.awt.print.Printable;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
public class PedidoServiceTest {
    @Mock
    private PedidoRepository pedidoRepository;

    @Mock
    private ProdutoRepository produtoRepository;

    @Mock
    private ClienteRepository clienteRepository;

    @Mock
    private ClienteService clienteService;

    @Mock
    private PedidoMapper pedidoMapper;

    @InjectMocks
    private PedidoService pedidoService;

    @Test
    void deveCriarPedidoComSucesso(){
        Cliente cliente = new Cliente();
        cliente.setId(1L);

        Pedido pedidoSalvo = new Pedido();
        pedidoSalvo.setCliente(cliente);
        pedidoSalvo.setStatus(StatusPedido.CRIADO);
        pedidoSalvo.setValorTotal(BigDecimal.ZERO);

        PedidoDTO dto = new PedidoDTO();
        dto.setStatus(StatusPedido.CRIADO);
        dto.setValorTotal(BigDecimal.ZERO);

        Mockito.when(clienteRepository.findById(1L)).thenReturn(Optional.of(cliente));
        Mockito.when(pedidoRepository.save(Mockito.any(Pedido.class))).thenReturn(pedidoSalvo);
        Mockito.when(pedidoMapper.toDTO(pedidoSalvo)).thenReturn(dto);

        PedidoDTO pedidoDTO = pedidoService.criarPedido(1L);

        Assertions.assertEquals(StatusPedido.CRIADO, pedidoDTO.getStatus());
        Assertions.assertEquals(BigDecimal.ZERO ,pedidoDTO.getValorTotal());
    }

    @Test
    void deveLancaExcecaoQuandoClienteNaoExiste(){
        Mockito.when(clienteRepository.findById(ArgumentMatchers.anyLong())).thenReturn(Optional.empty());

        Assertions.assertThrows(ClienteNotFoundException.class, () -> {
            pedidoService.criarPedido(1L);
        });
    }

    @Test
    void deveLancarExcecaoQuandoPedidoNaoPodeSerAlterado(){
        Pedido pedido1 = new Pedido();
        pedido1.setId(1L);
        pedido1.setStatus(StatusPedido.ENTREGUE);

        Mockito.when(pedidoRepository.findById(1L)).thenReturn(Optional.of(pedido1));

        Assertions.assertThrows(RuntimeException.class, () -> {
            pedidoService.adicionarItem(1L, 2L, 3);
        });
    }

    @Test
    void deveLancarExcecaoQuandoProdutoNaoExistir(){
        Pedido pedido1 = new Pedido();
        pedido1.setId(1L);
        pedido1.setStatus(StatusPedido.CRIADO);


        Mockito.when(pedidoRepository.findById(1L)).thenReturn(Optional.of(pedido1));
        Mockito.when(produtoRepository.findById(anyLong())).thenReturn(Optional.empty());


        Assertions.assertThrows(ProdutoNotFoundException.class, () -> {
           pedidoService.adicionarItem(1L, 1L, 2);
        });


    }

    @Test
    void deveLancarExcecaoQuandoProdutoIndisponivel(){
        Pedido pedido1 = new Pedido();
        pedido1.setId(1L);
        pedido1.setStatus(StatusPedido.CRIADO);

        Produto produto = new Produto();
        produto.setId(1L);
        produto.setAtivo(false);

        Mockito.when(pedidoRepository.findById(1L)).thenReturn(Optional.of(pedido1));
        Mockito.when(produtoRepository.findById(1L)).thenReturn(Optional.of(produto));

        Assertions.assertThrows(ProdutoIndisponivelException.class, () -> {
            pedidoService.adicionarItem(1L, 1L, 1);
        });

    }

    @Test
    void deveLancarExcecaoQuandoQuantidadeNegativa(){
        Pedido pedido1 = new Pedido();
        pedido1.setId(1L);
        pedido1.setStatus(StatusPedido.CRIADO);

        Produto produto = new Produto();
        produto.setId(1L);
        produto.setAtivo(true);
        produto.setEstoque(1);

        Mockito.when(pedidoRepository.findById(1L)).thenReturn(Optional.of(pedido1));
        Mockito.when(produtoRepository.findById(1L)).thenReturn(Optional.of(produto));

        Assertions.assertThrows(ProdutoIndisponivelException.class, () -> {
            pedidoService.adicionarItem(1L, 1L, -1);
        });
    }


    @Test
    void deveLancarExcecaoQuandoQuantidadeMaiorQueEstoque(){
        Pedido pedido1 = new Pedido();
        pedido1.setId(1L);
        pedido1.setStatus(StatusPedido.CRIADO);

        Produto produto = new Produto();
        produto.setId(1L);
        produto.setAtivo(true);
        produto.setEstoque(1);

        Mockito.when(pedidoRepository.findById(1L)).thenReturn(Optional.of(pedido1));
        Mockito.when(produtoRepository.findById(1L)).thenReturn(Optional.of(produto));

        Assertions.assertThrows(ProdutoIndisponivelException.class, () -> {
            pedidoService.adicionarItem(1L, 1L, 3);
        });
    }

    @Test
    void deveAdicionarItemComSucesso(){
        Pedido pedido1 = new Pedido();
        pedido1.setId(1L);
        pedido1.setStatus(StatusPedido.CRIADO);
        pedido1.setItemPedidos(new ArrayList<>());

        Produto produto = new Produto();
        produto.setPreco(BigDecimal.TEN);
        produto.setId(1L);
        produto.setAtivo(true);
        produto.setEstoque(5);

        ItemPedido itemPedido = new ItemPedido();
        itemPedido.setQuantidade(4);
        itemPedido.setPrecoUnitario(BigDecimal.TEN);
        itemPedido.setProduto(produto);
        itemPedido.setPedido(pedido1);

        PedidoDTO dto = new PedidoDTO();
        dto.setStatus(StatusPedido.CRIADO);
        dto.setValorTotal(BigDecimal.valueOf(40));


        Mockito.when(pedidoRepository.findById(1L)).thenReturn(Optional.of(pedido1));
        Mockito.when(produtoRepository.findById(1L)).thenReturn(Optional.of(produto));
        Mockito.when(pedidoRepository.save(any(Pedido.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));
        Mockito.when(pedidoMapper.toDTO(any(Pedido.class)))
                .thenReturn(dto);

        PedidoDTO resultado = pedidoService.adicionarItem(1L, 1L, 4);

        Assertions.assertEquals(StatusPedido.CRIADO, pedido1.getStatus());
        Assertions.assertEquals(BigDecimal.valueOf(40),pedido1.getValorTotal());

        verify(pedidoRepository).save(any(Pedido.class));
    }

    @Test
    void deveLancarExcecaoQuandoPedidoSemItens(){
        Pedido pedido = new Pedido();
        pedido.setId(1L);
        pedido.setStatus(StatusPedido.CRIADO);

        Mockito.when(pedidoRepository.findById(1L)).thenReturn(Optional.of(pedido));

        Assertions.assertThrows(PedidoNaoProcessavelException.class, () -> {
            pedidoService.pagarPedido(1L);
        });
    }

    @Test
    void deveLancarExcecaoQuandoStatusDiferenteDeCriado(){
        Pedido pedido = new Pedido();
        pedido.setId(1L);
        pedido.setStatus(StatusPedido.CANCELADO);
        pedido.setItemPedidos(new ArrayList<>());


        Mockito.when(pedidoRepository.findById(1L)).thenReturn(Optional.of(pedido));

        Assertions.assertThrows(PedidoNaoProcessavelException.class, () -> {
            pedidoService.pagarPedido(1L);
        });
    }

    @Test
    void deveLancarExcecaoQuandoExcederEstoque(){
        Pedido pedido = new Pedido();
        pedido.setId(1L);
        pedido.setStatus(StatusPedido.CRIADO);
        List<ItemPedido> a = new ArrayList<>();
        pedido.setItemPedidos(a);

        Produto produto = new Produto(1L, " ", BigDecimal.TWO, 3, true);
        ItemPedido itemPedido = new ItemPedido(1L, pedido, produto, 4, BigDecimal.TWO, BigDecimal.valueOf(8));

        a.add(itemPedido);

        Mockito.when(pedidoRepository.findById(1L)).thenReturn(Optional.of(pedido));

        Assertions.assertThrows(ProdutoIndisponivelException.class, () -> {
            pedidoService.pagarPedido(1L);
        });
    }

    @Test
    void devePagarPedidoComSucesso(){
        Pedido pedido = new Pedido();
        pedido.setId(1L);
        pedido.setStatus(StatusPedido.CRIADO);
        List<ItemPedido> a = new ArrayList<>();
        pedido.setItemPedidos(a);

        Produto produto = new Produto(1L, " ", BigDecimal.TWO, 3, true);
        ItemPedido itemPedido = new ItemPedido(1L, pedido, produto, 3, BigDecimal.TWO, BigDecimal.valueOf(6));

        a.add(itemPedido);

        PedidoDTO dto = new PedidoDTO();
        dto.setStatus(StatusPedido.PAGO);
        dto.setValorTotal(BigDecimal.valueOf(6));


        Mockito.when(pedidoRepository.findById(1L)).thenReturn(Optional.of(pedido));
        Mockito.when(pedidoRepository.save(any(Pedido.class)))
                .thenReturn(pedido);

        Mockito.when(pedidoMapper.toDTO(any(Pedido.class)))
                .thenReturn(dto);

        PedidoDTO result = pedidoService.pagarPedido(1L);

        Assertions.assertEquals(StatusPedido.PAGO, result.getStatus());
        Assertions.assertEquals(BigDecimal.valueOf(6), result.getValorTotal());
        Assertions.assertEquals(0, produto.getEstoque());

        Mockito.verify(pedidoRepository).save(pedido);
    }

    @Test
    void deveLancarExcecaoAoCancelarPedidoEntregue(){
        Pedido pedido = new Pedido();
        pedido.setId(1L);
        pedido.setStatus(StatusPedido.ENTREGUE);

        Mockito.when(pedidoRepository.findById(1L)).thenReturn(Optional.of(pedido));

        Assertions.assertThrows(PedidoNaoProcessavelException.class, () -> {
            pedidoService.cancelar(1L);
        });


    }

    @Test
    void deveDevolverEstoqueCasoPedidoEstejaPagoESejaCancelado(){
        Pedido pedido = new Pedido();
        pedido.setId(1L);
        pedido.setStatus(StatusPedido.PAGO);
        List<ItemPedido> pedidos = new ArrayList<>();

        Produto produto = new Produto(1L,"", BigDecimal.ONE, 5,true );

        ItemPedido itemPedido = new ItemPedido(1L, pedido, produto, 2, BigDecimal.ONE, BigDecimal.TWO);

        Produto produto2 = new Produto(2L,"", BigDecimal.ONE, 4,true );

        ItemPedido itemPedido2 = new ItemPedido(2L, pedido, produto2, 2, BigDecimal.ONE, BigDecimal.TWO);

        pedidos.add(itemPedido);
        pedidos.add(itemPedido2);
        pedido.setItemPedidos(pedidos);


        Assertions.assertEquals(5, produto.getEstoque());
        Assertions.assertEquals(4, produto2.getEstoque());
    }

    @Test
    void deveCancelarSemMexerNoEstoqueQuandoCriado(){
        Pedido pedido = new Pedido();
        pedido.setId(1L);
        pedido.setStatus(StatusPedido.CRIADO);
        List<ItemPedido> pedidos = new ArrayList<>();

        Produto produto = new Produto(1L,"", BigDecimal.ONE, 5,true );
        ItemPedido itemPedido = new ItemPedido(1L, pedido, produto, 2, BigDecimal.ONE, BigDecimal.TWO);
        Produto produto2 = new Produto(2L,"", BigDecimal.ONE, 4,true );
        ItemPedido itemPedido2 = new ItemPedido(2L, pedido, produto2, 2, BigDecimal.ONE, BigDecimal.TWO);

        pedidos.add(itemPedido);
        pedidos.add(itemPedido2);
        pedido.setItemPedidos(pedidos);


        Assertions.assertEquals(5, produto.getEstoque());
        Assertions.assertEquals(4, produto2.getEstoque());
    }


//

    @Test
    void deveLancarExcecaoQuandoClienteNaoExiste(){

        Assertions.assertThrows(ClienteNotFoundException.class, () ->  {
            pedidoService.listarPedidos(1L, Pageable.unpaged());
        });
    }


    @Test
    void deveListarPedidosComSucesso(){
        Page<Pedido> page = new PageImpl<>(List.of());

        Mockito.when(clienteRepository.existsById(1L)).thenReturn(true);
        Mockito.when(pedidoRepository.findByClienteId(1L, Pageable.unpaged())).thenReturn(page);

        Page<Pedido> resultado = pedidoService.listarPedidos(1L, Pageable.unpaged());

        Assertions.assertEquals(page, resultado);

        Mockito.verify(clienteRepository).existsById(1L);
        Mockito.verify(pedidoRepository).findByClienteId(1L, Pageable.unpaged());
    }

}
