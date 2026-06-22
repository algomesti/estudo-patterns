package com.algomes.patterns.factorymethod.domain;

public class SmsNotificacao implements Notificacao {

    private final String nome;
    private final int ddi;
    private final int ddd;
    private final String telefone;

    private SmsNotificacao(Builder builder ) {

        this.nome = builder.nome;
        this.ddd = builder.ddd;
        this.ddi = builder.ddi;
        this.telefone = builder.telefone;

    }

    @Override
    public void enviar(String mensagem) {

        System.out.printf("Nome: %s%n", this.nome);
        System.out.printf("DDI: %s%n", this.ddi);
        System.out.printf("DDD: %s%n", this.ddd);
        System.out.printf("Telefone: %s%n", this.telefone);
        System.out.printf("Mensagem: %s%n", mensagem);

    }

    @Override
    public String getTipo() {
        return "SMS";
    }

    public static class Builder {

        private final int ddi;
        private final int ddd;
        private final String telefone;
        private String nome;

        public Builder (int ddi, int ddd, String telefone) {
            this.ddi = ddi;
            this.ddd = ddd;
            this.telefone = telefone;
        }

        public Builder nome(String nome) {
            this.nome = nome;
            return this;
        }

        public SmsNotificacao build() {return new SmsNotificacao(this);}
    }

}
