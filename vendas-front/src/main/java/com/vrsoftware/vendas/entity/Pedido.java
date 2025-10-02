package com.vrsoftware.vendas.entity;

import java.util.UUID;

public class Pedido {
    private String id;
    private String produto;
    private int quantidade;
    private String status;

    public Pedido(String produto, int quantidade) {
        this.id = UUID.randomUUID().toString();
        this.produto = produto;
        this.quantidade = quantidade;
        this.status = "ENVIADO, AGUARDANDO PROCESSO";
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getProduto() {
        return produto;
    }

    public void setProduto(String produto) {
        this.produto = produto;
    }

    public int getQuantidade() {
        return quantidade;
    }

    public void setQuantidade(int quantidade) {
        this.quantidade = quantidade;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}
