package com.vrsoftware.vendas.service;

import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class PedidoStatusService {
    private final Map<UUID, String> status = new ConcurrentHashMap<>();

    public void set(UUID id, String s) {
        status.put(id, s);
    }

    public String get(UUID id) {
        return status.getOrDefault(id, "NAO_ENCONTRADO");
            }
}
