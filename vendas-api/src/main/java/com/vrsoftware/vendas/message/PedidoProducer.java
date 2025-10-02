package com.vrsoftware.vendas.message;

import com.vrsoftware.vendas.dto.Pedido;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Service;

@Service
public class PedidoProducer {
    private final RabbitTemplate rabbitTemplate;

    public PedidoProducer(RabbitTemplate rabbitTemplate) {
        this.rabbitTemplate = rabbitTemplate;
        this.rabbitTemplate.setMessageConverter(new org.springframework.amqp.support.converter.Jackson2JsonMessageConverter());
    }

    public void publicarPedido(Pedido pedido) {
        rabbitTemplate.convertAndSend("pedidos.entrada.thyago", pedido);
    }

    public void publicarStatusSucesso(Object statusObj) {
        rabbitTemplate.convertAndSend("pedidos.status.sucesso.thyago", statusObj);
    }

    public void publicarStatusFalha(Object statusObj) {
        rabbitTemplate.convertAndSend("pedidos.status.falha.thyago", statusObj);
    }
}
