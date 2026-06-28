package com.algomes.patterns.retry.domain;

public class ApiPagamentoInstavel implements ApiPagamento {

    private int chamadas = 0;
    private final int falhasAteRecuperar;

    public ApiPagamentoInstavel(int falhasAteRecuperar) {
        this.falhasAteRecuperar = falhasAteRecuperar;
    }

    @Override
    public String processar(String pedido) {
        chamadas++;
        System.out.println("  [API] Processando " + pedido + " (chamada #" + chamadas + ")...");
        if (chamadas <= falhasAteRecuperar) {
            throw new RuntimeException("API instável — falha transitória na chamada #" + chamadas);
        }
        return "Pagamento aprovado: " + pedido;
    }

    public void resetar() {
        chamadas = 0;
    }
}
