package com.algomes.patterns.factorymethod.serviceloader.providers;

import com.algomes.patterns.factorymethod.domain.Notificacao;

public class SmsNotificacaoSL implements Notificacao {

    public SmsNotificacaoSL() {}

    @Override
    public void enviar(String mensagem) {
        System.out.printf("[SMS] Mensagem: %s%n", mensagem);
    }

    @Override
    public String getTipo() { return "SMS"; }
}
