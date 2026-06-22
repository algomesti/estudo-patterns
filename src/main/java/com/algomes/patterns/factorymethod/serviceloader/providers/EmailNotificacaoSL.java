package com.algomes.patterns.factorymethod.serviceloader.providers;

import com.algomes.patterns.factorymethod.domain.Notificacao;

public class EmailNotificacaoSL implements Notificacao {

    public EmailNotificacaoSL() {}

    @Override
    public void enviar(String mensagem) {
        System.out.printf("[EMAIL] Mensagem: %s%n", mensagem);
    }

    @Override
    public String getTipo() { return "EMAIL"; }
}
