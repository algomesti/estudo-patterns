package com.algomes.patterns.decorator.domain.decorators;


import com.algomes.patterns.decorator.domain.ProcessadorDecorator;
import com.algomes.patterns.decorator.domain.ProcessadorRedacao;

public class CorrecaoOrtograficaDecorator extends ProcessadorDecorator {

    public CorrecaoOrtograficaDecorator(ProcessadorRedacao delegado) {
        super(delegado);
    }

    @Override
    public String processar(String texto) {
        String resultado = delegado.processar(texto);
        return resultado + "\n[Ortografia: sem erros detectados]";
    }
}
