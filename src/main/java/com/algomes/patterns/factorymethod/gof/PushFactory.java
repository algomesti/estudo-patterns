package com.algomes.patterns.factorymethod.gof;

import com.algomes.patterns.factorymethod.domain.Notificacao;
import com.algomes.patterns.factorymethod.domain.PushNotificacao;

public class PushFactory extends NotificacaoFactory {

    @Override
    public Notificacao criarNotificacao() {
        return new PushNotificacao.Builder("3424-23423-234234-23423423")
                .titulo("Teste")
                .build();
    }
}
