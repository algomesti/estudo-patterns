package com.algomes.patterns.builder;

import com.algomes.patterns.builder.domain.RelatorioAluno;

public class ComPattern {

    public static void main(String[] args) {

        RelatorioAluno relatorioAluno = new RelatorioAluno
            .Builder("Alexandre","Turma1")
                .mediaGeral(9.9)
                .totalFaltas(2)
                .totalAulas(103)
                .observacoes("Bom Aluno")
                .incluirGrafico(true)
            .build()
        ;
        relatorioAluno.exibir();
    }

}
