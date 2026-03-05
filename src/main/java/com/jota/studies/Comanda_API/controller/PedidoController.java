package com.jota.studies.Comanda_API.controller;

import com.jota.studies.Comanda_API.dto.AdicionarItemDTO;
import com.jota.studies.Comanda_API.dto.PedidoDTO;
import com.jota.studies.Comanda_API.mapper.PedidoMapper;
import com.jota.studies.Comanda_API.service.PedidoService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/pedidos")
public class PedidoController {

    @Autowired
    private PedidoService pedidoService;

    @Autowired
    private PedidoMapper mapper;

    @PostMapping("/{id}")
    public ResponseEntity<PedidoDTO> criarPedido(@PathVariable Long id){
        PedidoDTO pedidoDTO = pedidoService.criarPedido(id);
        return ResponseEntity.status(HttpStatus.CREATED).body(pedidoDTO);
    }

    @PostMapping("/{id}/itens")
    public ResponseEntity<PedidoDTO> adicionarItem(
            @PathVariable("id") @Valid Long idPedido,
            @RequestBody @Valid AdicionarItemDTO dto)
    {
        PedidoDTO pedidoDTO = pedidoService.adicionarItem(idPedido, dto.getIdProduto(), dto.getQuantidade());
        return ResponseEntity.ok(pedidoDTO);
    }

    @PostMapping("/{id}/pagar")
    public ResponseEntity<PedidoDTO> pagarPedido(@PathVariable @NotNull Long id){
        PedidoDTO pedidoDTO = pedidoService.pagarPedido(id);
        return ResponseEntity.ok(pedidoDTO);

    }

    @PostMapping("/{id}/cancelar")
    public ResponseEntity<PedidoDTO> cancelarPedido(@PathVariable @NotNull Long id){
        pedidoService.cancelar(id);
        return ResponseEntity.noContent().build();

    }

    @GetMapping("/{id}")
    public ResponseEntity<PedidoDTO> buscarPedido(@PathVariable @NotNull Long id){
        PedidoDTO pedidoDTO = pedidoService.buscarPedido(id);
        return ResponseEntity.ok(pedidoDTO);
    }

    @GetMapping()
    public Page<PedidoDTO> listarPedidos(@RequestParam Long clienteId, Pageable pageable){
        return pedidoService
                .listarPedidos(clienteId, pageable)
                .map(mapper::toDTO);
    }

}
