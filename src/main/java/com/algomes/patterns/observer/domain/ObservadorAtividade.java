package com.algomes.patterns.observer.domain;

public interface ObservadorAtividade {
    void onAtividadeConcluida(String nomeAluno, String nomeAtividade, double nota);
}
