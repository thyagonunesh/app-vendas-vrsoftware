package com.vrsoftware.vendas.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.vrsoftware.vendas.entity.Pedido;
import okhttp3.MediaType;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;

public class PedidoService {
    private static final String URL = "http://localhost:8080/api/pedidos";
    private static final MediaType JSON = MediaType.parse("application/json");

    private final OkHttpClient client = new OkHttpClient();
    private final ObjectMapper mapper = new ObjectMapper();

    public Pedido enviarPedido(Pedido pedido) throws Exception {
        String json = mapper.writeValueAsString(pedido);
        RequestBody body = RequestBody.create(json, JSON);
        Request request = new Request.Builder().url(URL).post(body).build();
        try (Response response = client.newCall(request).execute()) {
            if (!response.isSuccessful()) {
                throw new Exception("Falha no envio: " + response.code());
            }
            return pedido;
        }
    }
}
