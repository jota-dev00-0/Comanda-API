package com.jota.studies.Comanda_API.mapper;

import com.jota.studies.Comanda_API.dto.ProdutoDTO;
import com.jota.studies.Comanda_API.entity.Produto;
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
public interface ProdutoMapper {

    ProdutoDTO toDTO (Produto produto);

    List<ProdutoDTO> toDTOList (List<Produto> produtos);

    @Mapping(target = "id", ignore = true)
    Produto toEntity (ProdutoDTO produtoDTO);

}
