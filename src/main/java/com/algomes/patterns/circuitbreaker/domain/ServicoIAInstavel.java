package com.algomes.patterns.circuitbreaker.domain;

public class ServicoIAInstavel implements ServicoIA {

    private boolean disponivel = true;

    @Override
    public String corrigirRedacao(String texto) {
        if (!disponivel) {
            // Em produção, isso bloquearia a thread por 30s esperando um timeout
            throw new RuntimeException("Timeout: serviço de IA não respondeu");
        }
        return "[IA] Redação analisada. Nota estimada: 8.5/10";
    }

    public void simularQueda() {
        this.disponivel = false;
        System.out.println("[INFRA] *** Serviço de IA entrou em outage! ***\n");
    }

    public void simularRecuperacao() {
        this.disponivel = true;
        System.out.println("[INFRA] *** Serviço de IA se recuperou! ***\n");
    }

}
