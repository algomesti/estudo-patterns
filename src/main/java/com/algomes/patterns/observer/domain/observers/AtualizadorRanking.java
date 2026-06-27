package com.algomes.patterns.observer.domain.observers;

import com.algomes.patterns.observer.domain.ObservadorAtividade;

public class AtualizadorRanking implements ObservadorAtividade {

    @Override
    public void onAtividadeConcluida(String nomeAluno, String nomeAtividade, double nota) {
        System.out.println("  [Ranking]   Atualizando posição de " + nomeAluno + " com nota " + nota);
    }
}

