package com.algomes.patterns.bulkhead.sempattern;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

public class PlataformaCompartilhada {

    private final ExecutorService pool;

    public PlataformaCompartilhada(int nthreads) {
        pool = Executors.newFixedThreadPool(nthreads);
    }

    public Future<String> gerarRelatorio(String professor) {
        return pool.submit(() -> {
            Thread.sleep(3000);
            return String.format("Relatório do professor %s Finalizado", professor);
        });
    }

    public Future<String> processarSimulado(String aluno) {
        return pool.submit(() -> {
            Thread.sleep(200);
            return String.format("Simulado para o aluno %s processado", aluno);
        });
    }

    public void shutdown() {
        pool.shutdown();
    }


}
