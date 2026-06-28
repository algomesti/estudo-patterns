package com.algomes.patterns.retry.domain;

import java.util.function.Supplier;

public class RetryComBackoff {

    private final int maxTentativas;
    private final long baseMs;

    public RetryComBackoff(int maxTentativas, long baseMs) {
        this.maxTentativas = maxTentativas;
        this.baseMs = baseMs;
    }

    public String executar(Supplier<String> chamada) throws InterruptedException {

        for (int tentativa = 1; tentativa <= maxTentativas; tentativa++) {
            try {
                return chamada.get();
            } catch (Exception e) {
                if (tentativa == maxTentativas) {
                    throw new RuntimeException("Todas as " + maxTentativas + " tentativas falharam: " + e.getMessage());
                }

                long espera = baseMs * (long) Math.pow(2, tentativa - 1);
                long jitter = (long) (Math.random() * baseMs);
                long total  = espera + jitter;

                System.out.println("  Tentativa " + tentativa + " falhou. "
                        + "Aguardando " + total + "ms (backoff=" + espera + "ms + jitter=" + jitter + "ms)...");

                Thread.sleep(total);
            }
        }

        throw new RuntimeException("Não deveria chegar aqui");
    }

}
