package com.vrsoftware.vendas.message;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.rabbitmq.client.Channel;
import com.vrsoftware.vendas.config.RabbitConfig;
import com.vrsoftware.vendas.dto.Pedido;
import com.vrsoftware.vendas.dto.StatusPedido;
import com.vrsoftware.vendas.exception.ExcecaoDeProcessamento;
import com.vrsoftware.vendas.service.PedidoStatusService;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.amqp.support.AmqpHeaders;
import org.springframework.messaging.handler.annotation.Header;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.Random;
import java.util.UUID;

@Component
public class PedidoConsumer {

    private final PedidoProducer producer;
    private final PedidoStatusService statusService;
    private final ObjectMapper mapper = new ObjectMapper();
    private final Random random = new Random();

    public PedidoConsumer(PedidoProducer producer, PedidoStatusService statusService) {
        this.producer = producer;
        this.statusService = statusService;
    }

    @RabbitListener(queues = RabbitConfig.ENTRADA, containerFactory = "rabbitListenerContainerFactory")
    public void recebe(Pedido pedido, Channel channel,
                       @Header(AmqpHeaders.DELIVERY_TAG) long deliveryTag) throws Exception {

        UUID id = pedido.getId();

        try {
            statusService.set(id, "PROCESSANDO");
            System.out.println("Iniciando processamento do pedido " + id);

            // simula 1-3s
            Thread.sleep(1000 + random.nextInt(2000));

            double chance = random.nextDouble();
            if (chance < 0.2) { // 20% falha
                throw new ExcecaoDeProcessamento("Erro simulado para " + id);
            }

            // sucesso
            StatusPedido s = new StatusPedido(id, "SUCESSO", LocalDateTime.now(), null);
            producer.publicarStatusSucesso(s);
            statusService.set(id, "SUCESSO");
            channel.basicAck(deliveryTag, false);
            System.out.println("Processamento SUCESSO do pedido " + id);

        } catch (ExcecaoDeProcessamento ex) {
            channel.basicReject(deliveryTag, false); // vai para DLQ
            statusService.set(id, "FALHA");
            StatusPedido s = new StatusPedido(id, "FALHA", LocalDateTime.now(), ex.getMessage());
            producer.publicarStatusFalha(s);
            System.out.println("Processamento FALHOU do pedido " + id + " -> " + ex.getMessage());

        } catch (Exception ex) {
            channel.basicReject(deliveryTag, false);
            statusService.set(id, "FALHA");
            StatusPedido s = new StatusPedido(id, "FALHA", LocalDateTime.now(), ex.getMessage());
            producer.publicarStatusFalha(s);
            System.out.println("Processamento FALHOU (exception) do pedido " + id + " -> " + ex.getMessage());
        }
    }

}