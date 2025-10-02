package com.vrsoftware.vendas.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import jakarta.annotation.PostConstruct;
import org.springframework.context.annotation.Configuration;

@Configuration
public class JacksonConfig {

    private final ObjectMapper mapper;

    public JacksonConfig(ObjectMapper mapper) {
        this.mapper = mapper;
    }

    @PostConstruct
    public void setUp() {
        mapper.registerModule(new JavaTimeModule());
        mapper.findAndRegisterModules();
    }
}
