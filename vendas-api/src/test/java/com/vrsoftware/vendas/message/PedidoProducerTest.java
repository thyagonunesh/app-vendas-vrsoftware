package com.vrsoftware.vendas.message;

import com.vrsoftware.vendas.dto.Pedido;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.amqp.rabbit.core.RabbitTemplate;

import java.time.LocalDateTime;
import java.util.UUID;

import static org.mockito.Mockito.*;
import static org.mockito.Mockito.mock;

class PedidoProducerTest {

    private RabbitTemplate rabbitTemplate;
    private PedidoProducer producer;

    @BeforeEach
    void setup() {
        rabbitTemplate = mock(RabbitTemplate.class);
        producer = new PedidoProducer(rabbitTemplate);
    }

    @Test
    void devePublicarPedidoNaFilaCorreta() {
        Pedido p = new Pedido();
        p.setId(UUID.randomUUID());
        p.setProduto("Teste");
        p.setQuantidade(1);
        p.setDataCriacao(LocalDateTime.now());

        producer.publicarPedido(p);

        // verifica que convertAndSend foi chamado com a fila esperada e o objeto
        verify(rabbitTemplate, times(1)).convertAndSend("pedidos.entrada.thyago", p);
    }

    @Test
    void devePublicarStatusSucesso() {
        Object status = new Object();
        producer.publicarStatusSucesso(status);
        verify(rabbitTemplate, times(1)).convertAndSend("pedidos.status.sucesso.thyago", status);
    }
}