package com.algomes.patterns.decorator.domain.decorators;


import com.algomes.patterns.decorator.domain.ProcessadorDecorator;
import com.algomes.patterns.decorator.domain.ProcessadorRedacao;

public class ContagemPalavrasDecorator extends ProcessadorDecorator {

    public ContagemPalavrasDecorator(ProcessadorRedacao delegado) {
        super(delegado);
    }

    @Override
    public String processar(String texto) {
        String resultado = delegado.processar(texto);
        int palavras = texto.trim().split("\\s+").length;
        return resultado + "\n[Contagem: " + palavras + " palavras]";
    }
}
