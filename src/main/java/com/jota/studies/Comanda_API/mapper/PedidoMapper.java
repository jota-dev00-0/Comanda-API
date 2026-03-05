package com.jota.studies.Comanda_API.mapper;

import com.jota.studies.Comanda_API.dto.PedidoDTO;
import com.jota.studies.Comanda_API.entity.Pedido;
import org.mapstruct.Builder;
import org.mapstruct.InjectionStrategy;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;

@Mapper(
        componentModel = "spring",
        injectionStrategy = InjectionStrategy.CONSTRUCTOR,
        builder = @Builder(disableBuilder = true))
public interface PedidoMapper {

    @Mapping(source = "data", target = "dataDoPedido")
    @Mapping(source = "itemPedidos", target = "itens")
    @Mapping(source = "valorTotal", target = "valorTotal")
    PedidoDTO toDTO(Pedido pedido);

    List<PedidoDTO> toDTOList(List<Pedido> pedidos);

    @Mapping(target = "id", ignore = true)
    Pedido toEntity(PedidoDTO dto);
}
