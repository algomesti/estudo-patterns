package com.algomes.patterns.decorator.sempattern;

public class ProcessadorComOrtografia extends ProcessadorRedacao {

    @Override
    public String processar(String texto) {
        return texto + "\n[Ortografia: sem erros detectados]";
    }

}
