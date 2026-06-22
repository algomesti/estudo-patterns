package com.algomes.patterns.factorymethod.domain;

public class PushNotificacao implements Notificacao {

    private final String deviceToken;
    private final String titulo;

    private PushNotificacao(Builder builder) {

        this.deviceToken = builder.deviceToken;
        this.titulo = builder.titulo;

    }

    public static class Builder {

        private final String deviceToken;
        private String titulo;

        public Builder (String deviceToken) {
            this.deviceToken = deviceToken;
        }

        public Builder titulo(String titulo) {
            this.titulo = titulo;
            return this;
        }

        public PushNotificacao build() {return new PushNotificacao(this);}

    }

    @Override
    public void enviar(String mensagem) {

        System.out.printf("Token: %s%n", this.deviceToken);
        System.out.printf("Titulo: %s%n", this.titulo);
        System.out.printf("Mensagem: %s%n", mensagem);

    }

    @Override
    public String getTipo() {
        return "PUSH";
    }

}
