package com.algomes.patterns.factorymethod.gof;

public class ComPatternGoF {

    public static void main(String[] args) {
        NotificacaoFactory factory = new EmailFactory();
        factory.notificar("Teste por email");

        factory = new SmsFactory();
        factory.notificar("Teste por sms");

        factory = new PushFactory();
        factory.notificar("Teste por push");
    }
}
