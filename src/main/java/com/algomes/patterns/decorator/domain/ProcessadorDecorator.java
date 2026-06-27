package com.algomes.patterns.decorator.domain;



public abstract class ProcessadorDecorator implements ProcessadorRedacao {

    protected final ProcessadorRedacao delegado;

    protected ProcessadorDecorator(ProcessadorRedacao delegado) {
        this.delegado = delegado;
    }

    @Override
    public String processar(String texto) {
        return delegado.processar(texto);
    }

}
