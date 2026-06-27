package com.algomes.patterns.observer.domain.observers;

import com.algomes.patterns.observer.domain.ObservadorAtividade;

public class ConcessorBadge implements ObservadorAtividade {

    private static final double NOTA_MINIMA = 9.0;

    @Override
    public void onAtividadeConcluida(String nomeAluno, String nomeAtividade, double nota) {
        if (nota >= NOTA_MINIMA) {
            System.out.println("  [Badge]     " + nomeAluno + " ganhou badge de excelência em '" + nomeAtividade + "'!");
        } else {
            System.out.println("  [Badge]     " + nomeAluno + " ainda não atingiu nota para badge");
        }
    }
}

