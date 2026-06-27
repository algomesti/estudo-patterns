package com.algomes.patterns.decorator;


import com.algomes.patterns.decorator.domain.ProcessadorBase;
import com.algomes.patterns.decorator.domain.ProcessadorRedacao;
import com.algomes.patterns.decorator.domain.decorators.ContagemPalavrasDecorator;
import com.algomes.patterns.decorator.domain.decorators.CorrecaoOrtograficaDecorator;
import com.algomes.patterns.decorator.domain.decorators.DeteccaoPlagioDecorator;

/**
 * COM PATTERN — Decorator.
 *
 * Agora cada funcionalidade é uma classe independente que "envolve" a anterior.
 * Para qualquer combinação, basta empilhar decorators — sem duplicação de código.
 *
 * 3 funcionalidades continuam sendo 3 classes, independente das combinações.
 */
public class ComPattern {

    public static void main(String[] args) {
        String redacao = "A tecnologia transforma a educação de forma profunda e irreversível.";

        System.out.println("=== COM PATTERN — Decorator ===\n");

        // Configuração 1: só o processador base
        ProcessadorRedacao soBase = new ProcessadorBase();
        System.out.println("--- Só o base ---");
        System.out.println(soBase.processar(redacao));

        // Configuração 2: base + contagem
        ProcessadorRedacao comContagem = new ContagemPalavrasDecorator(new ProcessadorBase());
        System.out.println("\n--- Base + Contagem ---");
        System.out.println(comContagem.processar(redacao));

        // Configuração 3: base + plágio + ortografia (sem contagem)
        ProcessadorRedacao parcial = new CorrecaoOrtograficaDecorator(
                new DeteccaoPlagioDecorator(
                        new ProcessadorBase()));
        System.out.println("\n--- Base + Plágio + Ortografia ---");
        System.out.println(parcial.processar(redacao));

        // Configuração 4: completo — todas as camadas empilhadas
        ProcessadorRedacao completo = new CorrecaoOrtograficaDecorator(
                new DeteccaoPlagioDecorator(
                        new ContagemPalavrasDecorator(
                                new ProcessadorBase())));
        System.out.println("\n--- Completo (todas as camadas) ---");
        System.out.println(completo.processar(redacao));

        System.out.println("\n=== Ponto central ===");
        System.out.println("Nenhuma lógica foi duplicada.");
        System.out.println("Adicionar 'ResumoAutomaticoDecorator'? Uma classe nova.");
        System.out.println("Nada existente precisa ser tocado.");
    }
}
