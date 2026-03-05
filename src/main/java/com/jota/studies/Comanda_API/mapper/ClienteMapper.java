package com.jota.studies.Comanda_API.mapper;

import com.jota.studies.Comanda_API.dto.ClienteDTO;
import com.jota.studies.Comanda_API.entity.Cliente;
import org.mapstruct.Builder;
import org.mapstruct.InjectionStrategy;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;

@Mapper(
        componentModel = "spring",
        injectionStrategy = InjectionStrategy.CONSTRUCTOR,
        builder = @Builder(disableBuilder = true)
)
public interface ClienteMapper {

    ClienteDTO toDTO(Cliente cliente);

    List<ClienteDTO> toDTOList(List<Cliente> clientes);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "pedidos", ignore = true)
    Cliente toEntity(ClienteDTO clienteDTO);
}
