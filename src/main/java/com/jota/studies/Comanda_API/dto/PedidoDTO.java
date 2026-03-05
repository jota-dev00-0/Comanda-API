package com.jota.studies.Comanda_API.dto;

import com.jota.studies.Comanda_API.entity.Cliente;
import com.jota.studies.Comanda_API.entity.ItemPedido;
import com.jota.studies.Comanda_API.entity.enumerated.StatusPedido;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Getter
@Setter
public class PedidoDTO {

    private Cliente cliente;
    private LocalDateTime dataDoPedido;
    private StatusPedido status;
    private BigDecimal valorTotal;
    private List<ItemPedido> itens;

}
