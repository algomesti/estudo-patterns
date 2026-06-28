package com.algomes.patterns.retry;

import com.algomes.patterns.retry.domain.ApiPagamentoInstavel;
import com.algomes.patterns.retry.domain.RetryComBackoff;

public class ComPattern {

    public static void main(String[] args) {

        // Serviço que falha nas 3 primeiras chamadas e recupera na 4ª
        ApiPagamentoInstavel api = new ApiPagamentoInstavel(3);

        // Retry com até 5 tentativas, backoff base de 1 segundo
        RetryComBackoff retry = new RetryComBackoff(5, 1000);

        System.out.println("=== COM PATTERN — Retry com Backoff Exponencial ===\n");

        // ------------------------------------------------------------------
        // Caso 1: falha transitória — serviço se recupera antes do máximo
        // ------------------------------------------------------------------
        System.out.println("--- Pedido 1: falha transitória (serviço recupera na 4ª chamada) ---");
        try {
            String resultado = retry.executar(() -> api.processar("pedido-001"));
            System.out.println("  ✓ " + resultado);
        } catch (Exception e) {
            System.out.println("  ✗ " + e.getMessage());
        }

        System.out.println();
        api.resetar();

        // ------------------------------------------------------------------
        // Caso 2: falha definitiva — esgota todas as tentativas
        // ------------------------------------------------------------------
        ApiPagamentoInstavel apiSemRecuperacao = new ApiPagamentoInstavel(6);
        RetryComBackoff retryAgressivo = new RetryComBackoff(3, 500);

        System.out.println("--- Pedido 2: falha definitiva (esgota as 3 tentativas) ---");
        try {
            String resultado = retryAgressivo.executar(() -> apiSemRecuperacao.processar("pedido-002"));
            System.out.println("  ✓ " + resultado);
        } catch (Exception e) {
            System.out.println("  ✗ " + e.getMessage());
        }

    }

}
