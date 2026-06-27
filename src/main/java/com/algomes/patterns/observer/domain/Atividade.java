package com.algomes.patterns.observer.domain;

import java.util.ArrayList;
import java.util.List;

public class Atividade {

    private final List<ObservadorAtividade> observadores = new ArrayList<>();

    public void adicionarObservador(ObservadorAtividade o) {
        observadores.add(o);
    }

    public void removerObservador(ObservadorAtividade o) {
        observadores.remove(o);
    }

    public void concluir(String nomeAluno, String nomeAtividade, double nota) {
        System.out.println(">>> Atividade '" + nomeAtividade + "' concluída por " + nomeAluno + " | nota: " + nota);
        for (ObservadorAtividade o : observadores) {
            o.onAtividadeConcluida(nomeAluno, nomeAtividade, nota);
        }
    }
}

