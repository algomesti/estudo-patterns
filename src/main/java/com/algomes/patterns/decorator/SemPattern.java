package com.algomes.patterns.decorator;

import com.algomes.patterns.decorator.sempattern.*;

/**
 * SEM PATTERN — O problema da herança combinatória.
 *
 * Cenário: processador de redação que pode ter combinações de funcionalidades:
 *   - Contagem de palavras
 *   - Detecção de plágio
 *   - Correção ortográfica
 *
 * Com herança, cada combinação vira uma classe. 3 funcionalidades = 7 subclasses.
 * 4 funcionalidades = 15 subclasses. O número explode em 2^N - 1.
 */
public class SemPattern {

    public static void main(String[] args) {
        String redacao = "A tecnologia transforma a educação de forma profunda e irreversível.";

        System.out.println("=== SEM PATTERN — Herança Combinatória ===\n");
        System.out.println("Com 3 funcionalidades, precisamos de 7 classes:");
        System.out.println("  Contagem, Plagio, Ortografia,");
        System.out.println("  Contagem+Plagio, Contagem+Ortografia, Plagio+Ortografia,");
        System.out.println("  Contagem+Plagio+Ortografia\n");

        System.out.println("Se o cliente quer só contagem:");
        System.out.println(new ProcessadorComContagem().processar(redacao));

        System.out.println("Se o cliente quer só plágio:");
        System.out.println(new ProcessadorComPlagio().processar(redacao));

        System.out.println("Se o cliente quer contagem e plagio: ");
        System.out.println(new ProcessadorComContagemEPlagio().processar(redacao));

        System.out.println("Se o cliente quer contagem e ortografia: ");
        System.out.println(new ProcessadorComContagemEOrtografia().processar(redacao));

        System.out.println("Se o cliente quer plagio e ortografia: ");
        System.out.println(new ProcessadorComPlagioEOrtografia().processar(redacao));

        System.out.println("\nSe o cliente quer tudo:");
        System.out.println(new ProcessadorCompleto().processar(redacao));

        System.out.println("\nProblema: a lógica de contagem está copiada em");
        System.out.println("ProcessadorComContagem, ProcessadorComContagemEPlagio,");
        System.out.println("ProcessadorComContagemEOrtografia e ProcessadorCompleto.");
        System.out.println("Qualquer correção precisa ser feita em 4 lugares.");
        System.out.println("\nCom 4 funcionalidades seriam 15 classes. Com 5, seriam 31.");
    }
}
