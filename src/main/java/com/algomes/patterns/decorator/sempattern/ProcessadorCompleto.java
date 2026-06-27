package com.algomes.patterns.decorator.sempattern;

public class ProcessadorCompleto extends ProcessadorRedacao {

    @Override
    public String processar(String texto) {

        ProcessadorComContagem processadorComContagem = new ProcessadorComContagem();
        ProcessadorComPlagio processadorComPlagio = new ProcessadorComPlagio();
        ProcessadorComOrtografia processadorComOrtografia = new ProcessadorComOrtografia();

        return String.format("%s %s %s",
                processadorComContagem.processar(texto),
                processadorComPlagio.processar(texto),
                processadorComOrtografia.processar(texto)
        );

    }

}
