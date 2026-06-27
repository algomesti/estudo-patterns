package com.algomes.patterns.circuitbreaker;

import com.algomes.patterns.circuitbreaker.sempattern.ServicoIADireto;

/**
 * SEM PATTERN — Chamadas diretas a um serviço externo sem proteção.
 *
 * Cenário: plataforma chama a API de IA para corrigir redações.
 * O serviço de IA fica instável. O que acontece sem Circuit Breaker?
 */
public class SemPattern {

    public static void main(String[] args) throws InterruptedException {

        ServicoIADireto servico = new ServicoIADireto();

        System.out.println("=== SEM PATTERN — Sem Circuit Breaker ===\n");
        System.out.println("O serviço de IA está fora do ar.");
        System.out.println("Cada requisição bloqueia a thread por 1.5s (timeout simulado).\n");

        long inicio = System.currentTimeMillis();

        for (int i = 1; i <= 5; i++) {
            System.out.println("Requisição " + i + ":");
            try {
                String resultado = servico.corrigirRedacao("redacao_aluno_" + i + ".txt");
                System.out.println("  ✓ " + resultado);
            } catch (Exception e) {
                System.out.println("  ✗ Falha: " + e.getMessage());
            }
        }

        long duracao = System.currentTimeMillis() - inicio;
        System.out.println("\n--- Resultado ---");
        System.out.println("Tempo desperdiçado: " + duracao + "ms bloqueando threads");
        System.out.println("Em produção com timeout real de 30s: 5 usuários = 150s de threads bloqueadas");
        System.out.println("Com 100 usuários simultâneos: pool de threads esgota,");
        System.out.println("simulados e outras funcionalidades críticas param de responder.");
        System.out.println("\nO sistema não sabe que o serviço está fora — continua tentando.");
        System.out.println("Cada falha é descoberta só depois do timeout. Nunca fail fast.");
    }
}
