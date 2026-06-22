package com.algomes.patterns.builder;

import com.algomes.patterns.builder.sempattern.RelatorioAluno;

public class SemPattern {

    public static void main(String[] args) {

        RelatorioAluno relatorioAluno = new RelatorioAluno("Alexandre","Turma1");

        relatorioAluno.setMediaGeral(9.9);
        relatorioAluno.setTotalFaltas(2);
        relatorioAluno.setTotalAulas(103);
        relatorioAluno.setObservacoes("Bom Aluno");
        relatorioAluno.setIncluirGrafico(true);

        relatorioAluno.exibir();

    }
}


