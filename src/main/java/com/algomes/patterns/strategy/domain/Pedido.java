package com.algomes.patterns.strategy.domain;

public class Pedido {

    private EstrategiaFrete estrategia;

    public Pedido(EstrategiaFrete estrategia) {
        this.estrategia = estrategia;
    }

    public void setEstrategia(EstrategiaFrete estrategia) {
        this.estrategia = estrategia;
    }

    public double calcularFrete(double peso) {
        return this.estrategia.calcularFrete(peso);
    }

}
