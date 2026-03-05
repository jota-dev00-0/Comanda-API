package com.jota.studies.Comanda_API.dto;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class AdicionarItemDTO {
    private Long idProduto;
    private int quantidade;
}
