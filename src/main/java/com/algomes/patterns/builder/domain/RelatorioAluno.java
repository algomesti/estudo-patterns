package com.algomes.patterns.builder.domain;

public class RelatorioAluno {

    private final String nome;
    private final String turma;
    private final double mediaGeral;
    private final int totalAulas;
    private final int totalFaltas;
    private final String observacoes;
    private final boolean incluirGrafico;

    private RelatorioAluno(Builder builder) {

        this.nome = builder.nome;
        this.turma = builder.turma;
        this.mediaGeral = builder.mediaGeral;
        this.totalAulas = builder.totalAulas;
        this.totalFaltas = builder.totalFaltas;
        this.observacoes = builder.observacoes;
        this.incluirGrafico = builder.incluirGrafico;

    }

    public String getNome() {return this.nome;}
    public String getTurma() {return this.turma;}
    public double getMediaGeral() {return this.mediaGeral;}
    public int getTotalAulas() {return this.totalAulas;}
    public int getTotalFaltas() {return this.totalFaltas;}
    public String getObservacoes() {return this.observacoes;}
    public boolean getIncluirGrafico() {return this.incluirGrafico;}

    public void exibir() {

        System.out.println(String.format("Nome: %s", this.nome));
        System.out.println(String.format("Turma: %s", this.turma));
        System.out.println(String.format("Media Geral: %s", this.mediaGeral));
        System.out.println(String.format("Total de Aulas: %s", this.totalAulas));
        System.out.println(String.format("Total de Faltas: %s", this.totalFaltas));
        System.out.println(String.format("Observações: %s", this.observacoes));
        System.out.println(String.format("Incluir Gráfico: %s", this.incluirGrafico));

    }

    public static class Builder {

        private final String nome;
        private final String turma;
        private double mediaGeral;
        private int totalAulas;
        private int totalFaltas;
        private String observacoes;
        private boolean incluirGrafico;

        public Builder(String nome, String turma) {

            this.nome = nome;
            this.turma = turma;

        }

        public Builder mediaGeral(double mediaGeral) {

            this.mediaGeral = mediaGeral;
            return this;

        }

        public Builder totalAulas(int totalAulas) {

            this.totalAulas = totalAulas;
            return this;

        }

        public Builder totalFaltas(int totalFaltas) {

            this.totalFaltas = totalFaltas;
            return this;

        }

        public Builder observacoes(String observacoes) {

            this.observacoes = observacoes;
            return this;

        }

        public Builder incluirGrafico(boolean incluirGrafico) {

            this.incluirGrafico = incluirGrafico;
            return this;

        }

        public RelatorioAluno build() {
            return new RelatorioAluno(this);
        }

    }

}
