package com.algomes.patterns.factorymethod.serviceloader.providers;

import com.algomes.patterns.factorymethod.domain.Notificacao;

public class PushNotificacaoSL implements Notificacao {

    public PushNotificacaoSL() {}

    @Override
    public void enviar(String mensagem) {
        System.out.printf("[PUSH] Mensagem: %s%n", mensagem);
    }

    @Override
    public String getTipo() { return "PUSH"; }
}
