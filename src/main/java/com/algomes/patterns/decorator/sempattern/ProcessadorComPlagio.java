package com.algomes.patterns.decorator.sempattern;

public class ProcessadorComPlagio extends ProcessadorRedacao {

    @Override
    public String processar(String texto) {
        return texto + "\n[Plágio: 0% detectado]";
    }

}
