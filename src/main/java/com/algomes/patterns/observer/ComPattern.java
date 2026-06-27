package com.algomes.patterns.observer;

import com.algomes.patterns.observer.domain.Atividade;
import com.algomes.patterns.observer.domain.observers.AtualizadorRanking;
import com.algomes.patterns.observer.domain.observers.ConcessorBadge;
import com.algomes.patterns.observer.domain.observers.GeradorRelatorio;
import com.algomes.patterns.observer.domain.observers.RegistradorAnalytics;

public class ComPattern {

    public static void main(String[] args) {

        Atividade atividade = new Atividade();

        ConcessorBadge badge = new ConcessorBadge();

        atividade.adicionarObservador(new AtualizadorRanking());
        atividade.adicionarObservador(new GeradorRelatorio());
        atividade.adicionarObservador(badge);
        atividade.adicionarObservador(new RegistradorAnalytics());

        atividade.concluir("Alexandre", "Simulado de Matemática", 9.5);
        System.out.println();
        atividade.concluir("Maria", "Redação ENEM", 7.0);

        // badge em manutenção — desligar sem tocar em nenhuma outra classe
        System.out.println("\n--- Badge em manutenção: removendo observador ---\n");
        atividade.removerObservador(badge);
        atividade.concluir("Carlos", "Quiz de História", 8.5);
    }

}

