package com.algomes.patterns.observer;

import com.algomes.patterns.observer.sempattern.AtividadeService;

public class SemPattern {

    public static void main(String[] args) {
        AtividadeService service = new AtividadeService();

        service.concluirAtividade("Alexandre", "Simulado de Matemática", 9.5);
        System.out.println();
        service.concluirAtividade("Maria", "Redação ENEM", 7.0);
    }
}
