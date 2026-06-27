package com.algomes.patterns.observer.domain.observers;

import com.algomes.patterns.observer.domain.ObservadorAtividade;

public class GeradorRelatorio implements ObservadorAtividade {

    @Override
    public void onAtividadeConcluida(String nomeAluno, String nomeAtividade, double nota) {
        System.out.println("  [Relatório] Registrando '" + nomeAtividade + "' de " + nomeAluno + " para o professor");
    }
}

