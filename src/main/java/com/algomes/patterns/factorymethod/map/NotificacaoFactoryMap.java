package com.algomes.patterns.factorymethod.map;

import com.algomes.patterns.factorymethod.domain.EmailNotificacao;
import com.algomes.patterns.factorymethod.domain.Notificacao;
import com.algomes.patterns.factorymethod.domain.PushNotificacao;
import com.algomes.patterns.factorymethod.domain.SmsNotificacao;

import java.util.HashMap;
import java.util.Map;
import java.util.function.Supplier;

public class NotificacaoFactoryMap {

    private static final Map<String, Supplier<Notificacao>> registry = new HashMap<>();

    static {
        registry.put("EMAIL", () -> new EmailNotificacao
            .Builder("algomes.ti@gmail.com")
                .nome("Alexandre Gomes")
                .assunto("Teste ... ")
            .build()
        );
        registry.put("SMS", () -> new SmsNotificacao
            .Builder(55, 21, "987877654")
                .nome("Alexandre Gomes")
            .build()
        );
        registry.put("PUSH", () -> new PushNotificacao
            .Builder("13233-123123-12312-12321")
                .titulo("Teste 123")
            .build()
        );
    }

    public static Notificacao criar(String tipo) {
        Supplier<Notificacao> supplier = registry.get(tipo);
        if (supplier == null) {
            throw new IllegalArgumentException("Tipo desconhecido: " + tipo);
        }
        return supplier.get();
    }
}
