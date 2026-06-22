package com.algomes.patterns.factorymethod.gof;

import com.algomes.patterns.factorymethod.domain.Notificacao;
import com.algomes.patterns.factorymethod.domain.SmsNotificacao;

public class SmsFactory extends NotificacaoFactory {

    @Override
    public Notificacao criarNotificacao() {
        return new SmsNotificacao.Builder(55, 21, "9765465432")
                .nome("Alexandre Gomes")
                .build();
    }
}
