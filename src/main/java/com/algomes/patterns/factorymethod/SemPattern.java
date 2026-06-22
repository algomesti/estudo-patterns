package com.algomes.patterns.factorymethod;

import com.algomes.patterns.factorymethod.domain.EmailNotificacao;
import com.algomes.patterns.factorymethod.domain.PushNotificacao;
import com.algomes.patterns.factorymethod.domain.SmsNotificacao;

public class SemPattern {

    public static void main(String[] args) {

        if (args.length != 1) {
            System.out.println("Uso: java SemPattern <tipo>");
            System.out.println("Exemplo: java SemPattern EMAIL");
            return;
        }

        String tipo = args[0];

        if (tipo.equals("EMAIL")) {
            EmailNotificacao emailNotificacao = new EmailNotificacao
                .Builder("algomes.ti@gmail.com")
                    .nome("Alexandre Gomes")
                    .assunto("Testando")
                .build()
            ;
            emailNotificacao.enviar("Teste por email");
        } else if (tipo.equals("SMS")) {
            SmsNotificacao smsNotificacao = new SmsNotificacao
                .Builder(55, 21,"9765465432")
                    .nome("Alexandre Gomes")
                .build()
            ;
            smsNotificacao.enviar("teste por SMS");
        } else if (tipo.equals("PUSH")) {
            PushNotificacao pushNotificacao = new PushNotificacao
                .Builder("3424-23423-234234-23423423")
                    .titulo("Teste")
                .build()
            ;
            pushNotificacao.enviar("Teste por Push");
        }
    }

}
