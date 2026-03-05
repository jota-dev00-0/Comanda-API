package com.jota.studies.Comanda_API.entity.enumerated;

import java.util.Map;

public enum StatusPedido {
    ENTREGUE(Map.of()),
    CANCELADO(Map.of()),


    ENVIADO(Map.of(
            EventoPedido.ENRETGAR, ENTREGUE,
            EventoPedido.CANCELAR, CANCELADO
    )),

    PREPARANDO(Map.of(
            EventoPedido.ENVIAR, ENVIADO,
            EventoPedido.CANCELAR, CANCELADO
    )),

    PAGO(Map.of(
            EventoPedido.PREPARAR, PREPARANDO,
            EventoPedido.CANCELAR, CANCELADO
    )),

    CRIADO(Map.of(
            EventoPedido.PAGAR, PAGO,
            EventoPedido.CANCELAR, CANCELADO
    ));

    private final Map<EventoPedido, StatusPedido> transicoes;

    StatusPedido(Map<EventoPedido, StatusPedido> transicoes) {
        this.transicoes = transicoes;
    }

    public boolean isFinal (){
        if (this == ENTREGUE || this == CANCELADO){
            return true;
        }
        return false;
    }

    public StatusPedido aplicar (EventoPedido evento){
        StatusPedido destino = transicoes.get(evento);

        if (evento == null){
            throw new IllegalStateException("Trasincao Invalida: " + this + " -> " + evento);
        }

        return destino;
    }
}
