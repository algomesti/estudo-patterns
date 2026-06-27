package com.algomes.patterns.circuitbreaker.sempattern;

public class ServicoIADireto {

    public String corrigirRedacao(String texto) throws InterruptedException {

        System.out.println("  → Aguardando resposta do serviço de IA...");
        Thread.sleep(1500); // simula a thread bloqueada esperando o timeout
        throw new RuntimeException("Timeout: serviço de IA não respondeu após 30s");

    }

}
