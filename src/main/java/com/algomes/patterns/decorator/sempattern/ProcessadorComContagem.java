package com.algomes.patterns.decorator.sempattern;



public class ProcessadorComContagem extends ProcessadorRedacao {

    @Override
    public String processar(String texto) {
        int palavras = texto.trim().split("\\s+").length;
        return texto + "\n[Contagem: " + palavras + " palavras]";
    }

}
