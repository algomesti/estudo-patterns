package com.algomes.patterns.bulkhead;

import com.algomes.patterns.bulkhead.sempattern.PlataformaCompartilhada;

import java.util.concurrent.ExecutionException;
import java.util.concurrent.Future;

public class SemPattern {

    public static void main(String[] args) throws ExecutionException, InterruptedException {

        String s1 = "Alexandre";
        String s2 = "Gabriel";
        String s3 = "Cristiane";
        String s4 = "Pedro";
        String s5 = "Fernando";
        String s6 = "Guilherme";
        PlataformaCompartilhada plataformaCompartilhada = new PlataformaCompartilhada(4);

        long ini1 = System.currentTimeMillis();
        Future<String> futureString1 = plataformaCompartilhada.gerarRelatorio(s1);


        long ini2 = System.currentTimeMillis();
        Future<String> futureString2 = plataformaCompartilhada.gerarRelatorio(s2);

        long ini3 = System.currentTimeMillis();
        Future<String> futureString3 = plataformaCompartilhada.gerarRelatorio(s3);

        long ini4 = System.currentTimeMillis();
        Future<String> futureString4 = plataformaCompartilhada.gerarRelatorio(s4);

        long ini5 = System.currentTimeMillis();
        Future<String> futureString5 = plataformaCompartilhada.processarSimulado(s5);

        long ini6 = System.currentTimeMillis();
        Future<String> futureString6 = plataformaCompartilhada.processarSimulado(s6);


        String st5 = futureString5.get();
        long fim5 = System.currentTimeMillis() - ini5;

        String st6 = futureString6.get();
        long fim6 = System.currentTimeMillis() - ini6;

        String st1 = futureString1.get();
        long fim1 = System.currentTimeMillis() - ini1;

        String st2 = futureString2.get();
        long fim2 = System.currentTimeMillis() - ini2;

        String st3 = futureString3.get();
        long fim3 = System.currentTimeMillis() - ini3;

        String st4 = futureString4.get();
        long fim4 = System.currentTimeMillis() - ini4;


        System.out.println(String.format("[%s]: Tempo de demora %d ms, resposta: %s",s1, fim1, st1 ));
        System.out.println(String.format("[%s]: Tempo de demora %d ms, resposta: %s",s2, fim2, st2 ));
        System.out.println(String.format("[%s]: Tempo de demora %d ms, resposta: %s",s3, fim3, st3 ));
        System.out.println(String.format("[%s]: Tempo de demora %d ms, resposta: %s",s4, fim4, st4 ));
        System.out.println(String.format("[%s]: Tempo de demora %d ms, resposta: %s",s5, fim5, st5 ));
        System.out.println(String.format("[%s]: Tempo de demora %d ms, resposta: %s",s6, fim6, st6 ));

        plataformaCompartilhada.shutdown();


    }

}
