package com.algomes.patterns.factorymethod.serviceloader.providers;

import com.algomes.patterns.factorymethod.domain.Notificacao;

public class WhatsAppNotificacaoSL implements Notificacao {

    public WhatsAppNotificacaoSL() {}

    @Override
    public void enviar(String mensagem) {
        System.out.printf("[WHATSAPP] Mensagem: %s%n", mensagem);
    }

    @Override
    public String getTipo() { return "WHATSAPP"; }
}
