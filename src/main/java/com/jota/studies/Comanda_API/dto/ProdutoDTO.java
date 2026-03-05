package com.jota.studies.Comanda_API.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
public class ProdutoDTO {
    private String descricao;

    @NotNull
    private BigDecimal preco;

    @NotNull
    private int estoque;

    @NotNull
    private boolean ativo;
}
