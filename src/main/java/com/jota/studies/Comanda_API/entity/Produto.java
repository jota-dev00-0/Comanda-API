package com.jota.studies.Comanda_API.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;

@Entity
@Table(name = "produtos")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Produto {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Size(max = 200)
    @Column(name = "descricao", length = 200)
    private String descricao;

    @NotNull
    @Column(name = "preco", nullable = false)
    private BigDecimal preco;

    @NotNull
    @Column(name = "estoque", nullable = false)
    private int estoque;

    @NotNull
    @Column(name = "ativo", nullable = false)
    private boolean ativo;


    public boolean estoqueVazio(int estoque){
        if (estoque < 1){
            return true;
        }
        return false;
    }

}
