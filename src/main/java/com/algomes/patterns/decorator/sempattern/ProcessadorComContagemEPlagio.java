package com.algomes.patterns.decorator.sempattern;

    public class ProcessadorComContagemEPlagio extends ProcessadorRedacao  {

    @Override
    public String processar(String texto) {

        ProcessadorComContagem processadorComContagem = new ProcessadorComContagem();
        ProcessadorComPlagio processadorComPlagio = new ProcessadorComPlagio();

        return String.format("%s %s",
                processadorComContagem.processar(texto),
                processadorComPlagio.processar(texto)
        );

    }

}
