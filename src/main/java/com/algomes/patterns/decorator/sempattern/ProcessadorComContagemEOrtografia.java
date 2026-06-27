package com.algomes.patterns.decorator.sempattern;

public class ProcessadorComContagemEOrtografia extends ProcessadorRedacao {

    @Override
    public String processar(String texto) {

        ProcessadorComContagem processadorComContagem = new ProcessadorComContagem();
        ProcessadorComOrtografia processadorComOrtografia = new ProcessadorComOrtografia();

        return String.format("%s %s",
                processadorComContagem.processar(texto),
                processadorComOrtografia.processar(texto)
        );

    }

}
