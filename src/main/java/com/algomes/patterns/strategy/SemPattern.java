package com.algomes.patterns.strategy;

public class SemPattern {

    public static void main(String[] args) {

        if (args.length != 2) {
            System.out.println("Uso: java SemPattern <tipo> <peso>");
            System.out.println("Exemplo: java SemPattern CORREIOS 3.5");
            return;
        }

        String tipo = args[0];
        double peso = Double.parseDouble(args[1]);
        System.out.printf("%sO Frete com o peso: %s por %s será %s%s", "\n\n",peso, tipo, SemPattern.calcularFrete(tipo, peso),"\n\n");

    }

    public static double calcularFrete(String tipo, double peso) {

        return switch (tipo) {
            case "CORREIOS" -> peso * 5.0;
            case "SEDEX" -> peso * 9.0 + 10.0;
            case "MOTOBOY" -> peso * 15.0;
            default -> 0.0;
        };

    }

}
