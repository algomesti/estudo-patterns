package com.algomes.patterns.bulkhead.domain;

import java.util.concurrent.*;

public class Bulkhead {

    private final ThreadPoolExecutor pool;
    private final String nome;

    public Bulkhead(String nome, int maxThreads, int capacity) {
        this.nome = nome;
        this.pool = new ThreadPoolExecutor(
                maxThreads,
                maxThreads,
                0L, TimeUnit.MILLISECONDS,
                new ArrayBlockingQueue<>(capacity),
                new ThreadPoolExecutor.AbortPolicy()
        );

    }

    public Future<String> submeter(Callable<String> tarefa) {

        try {

            return pool.submit(tarefa);

        } catch (RejectedExecutionException e) {

            throw new RuntimeException(String.format("[Bulkhead: %s] Pool cheio — requisição rejeitada", nome));

        }

    }
    public void shutdown() {
        pool.shutdown();
    }

}
