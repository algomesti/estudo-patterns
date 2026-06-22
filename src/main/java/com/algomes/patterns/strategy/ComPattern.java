package com.algomes.patterns.strategy;

import com.algomes.patterns.strategy.domain.Pedido;
import com.algomes.patterns.strategy.infrastructure.FreteCorreios;
import com.algomes.patterns.strategy.infrastructure.FreteMotoboy;
import com.algomes.patterns.strategy.infrastructure.FreteSedex;

public class ComPattern {

    public static void main(String[] args) {


        if (args.length != 1) {
            System.out.println("Uso: java ComPattern <peso>");
            System.out.println("Exemplo: java ComPattern 3.5");
            return;
        }

        double peso = Double.parseDouble(args[0]);
        Pedido pedido = new Pedido(new FreteCorreios());
        System.out.printf("O Frete (Correios) com o peso: %s será %s%s", peso, pedido.calcularFrete(peso),"\n\n");

        pedido.setEstrategia(new FreteSedex());
        System.out.printf("O Frete (Sedex) com o peso: %s será %s%s", peso, pedido.calcularFrete(peso),"\n\n");

        pedido.setEstrategia(new FreteMotoboy());
        System.out.printf("O Frete (Motoboy) com o peso: %s será %s%s", peso, pedido.calcularFrete(peso),"\n\n");

        // adicionar Jadlog? só criar a classe e injetar
        // pedido.setEstrategia(new FreteJadlog());
        // System.out.println(pedido.calcularFrete(3.0));  // Jadlog
    }

}