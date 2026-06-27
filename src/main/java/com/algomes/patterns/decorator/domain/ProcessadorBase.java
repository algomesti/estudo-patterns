package com.algomes.patterns.decorator.domain;

public class ProcessadorBase implements ProcessadorRedacao {

    @Override
    public String processar(String texto) {
        return texto;
    }

}
