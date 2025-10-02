package com.vrsoftware.vendas.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.springframework.amqp.core.*;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.amqp.rabbit.config.SimpleRabbitListenerContainerFactory;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.HashMap;
import java.util.Map;

@Configuration
public class RabbitConfig {

    public static final String ENTRADA = "pedidos.entrada.thyago";
    public static final String ENTRADA_DLQ = "pedidos.entrada.thyago.dlq";
    public static final String SUCESSO = "pedidos.status.sucesso.thyago";
    public static final String FALHA = "pedidos.status.falha.thyago";

    @Bean
    public Queue entradaQueue() {
        Map<String, Object> args = new HashMap<>();
        // usa default exchange (empty) + routing key para DLQ
        args.put("x-dead-letter-exchange", "");
        args.put("x-dead-letter-routing-key", ENTRADA_DLQ);
        return new Queue(ENTRADA, true, false, false, args);
    }

    @Bean
    public Queue entradaDlqQueue() {
        return new Queue(ENTRADA_DLQ, true);
    }

    @Bean
    public Queue sucessoQueue() {
        return new Queue(SUCESSO, true);
    }

    @Bean
    public Queue falhaQueue() {
        return new Queue(FALHA, true);
    }

    // listener factory com ack manual
    @Bean
    public SimpleRabbitListenerContainerFactory rabbitListenerContainerFactory(
            ConnectionFactory cf,
            Jackson2JsonMessageConverter converter) { // injeta o bean
        SimpleRabbitListenerContainerFactory f = new SimpleRabbitListenerContainerFactory();
        f.setConnectionFactory(cf);
        f.setMessageConverter(converter); // usa o converter com JavaTimeModule
        f.setAcknowledgeMode(AcknowledgeMode.MANUAL);
        return f;
    }

    @Bean
    public Jackson2JsonMessageConverter jackson2JsonMessageConverter() {
        ObjectMapper mapper = new ObjectMapper();
        // registra módulo para LocalDateTime
        mapper.registerModule(new JavaTimeModule());
        // evita serializar datas como timestamps
        mapper.findAndRegisterModules();
        return new Jackson2JsonMessageConverter(mapper);
    }

}
