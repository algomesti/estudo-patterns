package com.algomes.patterns.factorymethod.gof;

import com.algomes.patterns.factorymethod.domain.EmailNotificacao;
import com.algomes.patterns.factorymethod.domain.Notificacao;

public class EmailFactory extends NotificacaoFactory {

    @Override
    public Notificacao criarNotificacao() {
        return new EmailNotificacao.Builder("algomes.ti@gmail.com")
                .nome("Alexandre Gomes")
                .assunto("Teste Assunto")
                .build();
    }
}
