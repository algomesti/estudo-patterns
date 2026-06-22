package com.algomes.patterns.factorymethod.domain;

public class EmailNotificacao implements Notificacao {

    private final String nome;
    private final String email;
    private final String assunto;

    private EmailNotificacao(Builder builder ) {

        this.nome = builder.nome;
        this.email = builder.email;
        this.assunto = builder.assunto;

    }

    @Override
    public void enviar(String mensagem) {

        System.out.printf("Nome: %s%n", this.nome);
        System.out.printf("Email: %s%n", this.email);
        System.out.printf("Assunto: %s%n", this.assunto);
        System.out.printf("Mensagem: %s%n", mensagem);

    }

    @Override
    public String getTipo() {
        return "EMAIL";
    }

    public static class Builder {

        private final String email;
        private String nome;
        private String assunto;

        public Builder (String email) {
            this.email = email;
        }

        public Builder nome(String nome) {
            this.nome = nome;
            return this;
        }

        public Builder assunto(String assunto) {
            this.assunto = assunto;
            return this;
        }

        public EmailNotificacao build() {  return new EmailNotificacao(this); }

    }

}
