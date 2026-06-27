package com.algomes.patterns.decorator.sempattern;

public class ProcessadorComPlagioEOrtografia extends ProcessadorRedacao {

    @Override
    public String processar(String texto) {

        ProcessadorComPlagio processadorComPlagio = new ProcessadorComPlagio();
        ProcessadorComOrtografia processadorComOrtografia = new ProcessadorComOrtografia();

        return String.format("%s %s",
                processadorComPlagio.processar(texto),
                processadorComOrtografia.processar(texto)
        );

    }

}
