package com.algomes.patterns.factorymethod.serviceloader;

import com.algomes.patterns.factorymethod.domain.Notificacao;

public class ComPatternServiceLoader {

    public static void main(String[] args) {
        if (args.length != 1) {
            System.out.println("Uso: java ComPatternServiceLoader <tipo>");
            System.out.println("Exemplo: java ComPatternServiceLoader EMAIL");
            return;
        }
        Notificacao notificacao = NotificacaoFactoryServiceLoader.criar(args[0]);
        notificacao.enviar("Sua prova começa em 30 minutos!");
    }
}
