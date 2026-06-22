package com.algomes.patterns.factorymethod.serviceloader;

import com.algomes.patterns.factorymethod.domain.Notificacao;

import java.util.ServiceLoader;

public class NotificacaoFactoryServiceLoader {

    public static Notificacao criar(String tipo) {
        return ServiceLoader.load(Notificacao.class)
                .stream()
                .map(ServiceLoader.Provider::get)
                .filter(n -> n.getTipo().equals(tipo))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Tipo desconhecido: " + tipo));
    }
}
