package com.algomes.patterns.factorymethod.map;

import com.algomes.patterns.factorymethod.domain.Notificacao;

public class ComPatternMap {

    public static void main(String[] args) {
        if (args.length != 1) {
            System.out.println("Uso: java ComPatternMap <tipo>");
            System.out.println("Exemplo: java ComPatternMap EMAIL");
            return;
        }
        Notificacao notificacao = NotificacaoFactoryMap.criar(args[0]);
        notificacao.enviar("Sua prova começa em 30 minutos!");
    }
}
