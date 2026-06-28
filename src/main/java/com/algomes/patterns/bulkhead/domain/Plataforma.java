package com.algomes.patterns.bulkhead.domain;

import java.util.concurrent.Future;

public class Plataforma {

    private final Bulkhead bulkheadRelatorio = new Bulkhead("Relatorios", 3, 1);
    private final Bulkhead bulkheadSimulado = new Bulkhead("Simulados", 3, 1);

    public Future<String> processarSimulado(String aluno) {
        return this.bulkheadSimulado.submeter(() -> {
            Thread.sleep(200);
            return String.format("Simulado do aluno %s processado", aluno);
        });
    }

    public Future<String> gerarRelatorio(String professor) {
        return this.bulkheadRelatorio.submeter(() -> {
            Thread.sleep(3000);
            return String.format("Relatório do professor %s finalizado", professor);
        });
    }

    public void shutdown() {
        this.bulkheadRelatorio.shutdown();
        this.bulkheadSimulado.shutdown();
    }

}
