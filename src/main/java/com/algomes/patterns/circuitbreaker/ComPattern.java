package com.algomes.patterns.circuitbreaker;


import com.algomes.patterns.circuitbreaker.domain.CircuitBreaker;
import com.algomes.patterns.circuitbreaker.domain.ServicoIAInstavel;

public class ComPattern {

    public static void main(String[] args) throws InterruptedException {

        ServicoIAInstavel servico = new ServicoIAInstavel();
        CircuitBreaker cb = new CircuitBreaker(3, 3000); // abre em 3 falhas, cooldown de 3s

        System.out.println("=== COM PATTERN — Circuit Breaker ===");
        System.out.println("Configuração: abre após 3 falhas consecutivas, cooldown de 3s\n");

        // ------------------------------------------------------------------
        // Fase 1: Sistema operando normalmente — circuit CLOSED
        // ------------------------------------------------------------------
        System.out.println("--- Fase 1: Sistema normal (CLOSED) ---");
        chamar(cb, servico, "redacao_001");
        chamar(cb, servico, "redacao_002");

        // Serviço de IA cai
        servico.simularQueda();

        // ------------------------------------------------------------------
        // Fase 2: Falhas se acumulam — circuit abre (CLOSED → OPEN)
        // ------------------------------------------------------------------
        System.out.println("--- Fase 2: Falhas acumulando (CLOSED → OPEN) ---");
        chamar(cb, servico, "redacao_003"); // falha 1
        chamar(cb, servico, "redacao_004"); // falha 2
        chamar(cb, servico, "redacao_005"); // falha 3 → circuit ABRE

        // ------------------------------------------------------------------
        // Fase 3: Circuit OPEN — fail fast sem chamar o serviço
        // ------------------------------------------------------------------
        System.out.println("\n--- Fase 3: Circuit OPEN — fail fast imediato ---");
        chamar(cb, servico, "redacao_006"); // rejeitado sem chamar o serviço
        chamar(cb, servico, "redacao_007"); // rejeitado sem chamar o serviço

        System.out.println("\n[Demo] Aguardando cooldown de 3s (OPEN → HALF_OPEN)...");
        Thread.sleep(3100);

        // Serviço se recupera durante o cooldown
        servico.simularRecuperacao();

        // ------------------------------------------------------------------
        // Fase 4: HALF_OPEN — uma chamada de teste verifica a recuperação
        // ------------------------------------------------------------------
        System.out.println("--- Fase 4: Testando recuperação (HALF_OPEN) ---");
        chamar(cb, servico, "redacao_008"); // chamada de teste → sucesso → CLOSED

        // ------------------------------------------------------------------
        // Fase 5: Sistema normalizado — circuit CLOSED novamente
        // ------------------------------------------------------------------
        System.out.println("\n--- Fase 5: Sistema normalizado (CLOSED) ---");
        chamar(cb, servico, "redacao_009");
        chamar(cb, servico, "redacao_010");

    }

    private static void chamar(CircuitBreaker cb, ServicoIAInstavel servico, String id) {
        try {
            String resultado = cb.executar(() -> servico.corrigirRedacao(id));
            System.out.println("  ✓ [" + id + "] " + resultado);
        } catch (Exception e) {
            System.out.println("  ✗ [" + id + "] " + e.getMessage());
        }
    }

}
