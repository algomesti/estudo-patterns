package com.algomes.patterns.builder.sempattern;

public class RelatorioAluno {

    private final String nome;
    private final String turma;
    private double mediaGeral;
    private int totalAulas;
    private int totalFaltas;
    private String observacoes;
    private boolean incluirGrafico;

    public RelatorioAluno(String nome, String turma) {

        this.nome = nome;
        this.turma =turma;
    }

    public void setMediaGeral(double mediaGeral) {
        this.mediaGeral = mediaGeral;
    }
    public void setTotalAulas(int totalAulas) {
        this.totalAulas = totalAulas;
    }
    public void setTotalFaltas(int totalFaltas) {
        this.totalFaltas = totalFaltas;
    }
    public void setObservacoes(String observacoes) {
        this.observacoes = observacoes;
    }
    public void setIncluirGrafico(boolean incluirGrafico) {
        this.incluirGrafico = incluirGrafico;
    }

    public String getNome() {
        return this.nome;
    }
    public String getTurma() {
        return this.turma;
    }
    public double getMediaGeral() {
        return this.mediaGeral;
    }
    public int getTotalAulas() {
        return this.totalAulas;
    }
    public int getTotalFaltas() {
        return this.totalFaltas;
    }
    public String getObservacoes() {
        return this.observacoes;
    }
    public boolean getIncluirGrafico() {
        return this.incluirGrafico;
    }

    public void exibir() {

        System.out.println(String.format("Nome: %s", this.nome));
        System.out.println(String.format("Turma: %s", this.turma));
        System.out.println(String.format("Media Geral: %s", this.mediaGeral));
        System.out.println(String.format("Total de Aulas: %s", this.totalAulas));
        System.out.println(String.format("Total de Faltas: %s", this.totalFaltas));
        System.out.println(String.format("Observações: %s", this.observacoes));
        System.out.println(String.format("Incluir Gráfico: %s", this.incluirGrafico));

    }

}
