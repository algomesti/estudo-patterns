package com.algomes.patterns.observer.domain.observers;

import com.algomes.patterns.observer.domain.ObservadorAtividade;

public class RegistradorAnalytics implements ObservadorAtividade {

    @Override
    public void onAtividadeConcluida(String nomeAluno, String nomeAtividade, double nota) {
        System.out.println("  [Analytics] evento: aluno=" + nomeAluno + ", atividade=" + nomeAtividade + ", nota=" + nota);
    }
}

