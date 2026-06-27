package com.algomes.patterns.decorator.domain.decorators;


import com.algomes.patterns.decorator.domain.ProcessadorDecorator;
import com.algomes.patterns.decorator.domain.ProcessadorRedacao;

public class DeteccaoPlagioDecorator extends ProcessadorDecorator {

    public DeteccaoPlagioDecorator(ProcessadorRedacao delegado) {
        super(delegado);
    }

    @Override
    public String processar(String texto) {
        String resultado = delegado.processar(texto);
        return resultado + "\n[Plágio: 0% detectado]";
    }
}
