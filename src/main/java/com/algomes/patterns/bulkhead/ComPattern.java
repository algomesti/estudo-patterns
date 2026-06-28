package com.algomes.patterns.bulkhead;

import com.algomes.patterns.bulkhead.domain.Plataforma;

import java.util.concurrent.ExecutionException;
import java.util.concurrent.Future;

public class ComPattern {

    public static void main(String[] args) throws ExecutionException, InterruptedException {

        Plataforma plataforma = new Plataforma();

        String s1 = "Alexandre";
        String s2 = "Gabriel";
        String s3 = "Cristiane";
        String s4 = "Pedro";
        String s5 = "Fernando";
        String s6 = "Guilherme";
        String s7 = "Marcos";
        String s8 = "Claudia";
        String s9 = "Daniel";
        String s0 = "Mario";
        String current = null;

        Future<String> futureString1 = null;
        Future<String> futureString2 = null;
        Future<String> futureString3 = null;
        Future<String> futureString4 = null;
        Future<String> futureString5 = null;
        Future<String> futureString6 = null;
        Future<String> futureString7 = null;
        Future<String> futureString8 = null;
        Future<String> futureString9 = null;
        Future<String> futureString0 = null;

        long ini = System.currentTimeMillis();

        try {

            current = s0;
            futureString0 = plataforma.processarSimulado(current);
            current = s1;
            futureString1 = plataforma.gerarRelatorio(current);
            current = s2;
            futureString2 = plataforma.gerarRelatorio(current);
            current = s3;
            futureString3 = plataforma.gerarRelatorio(current);
            current = s4;
            futureString4 = plataforma.processarSimulado(current);
            current = s5;
            futureString5 = plataforma.processarSimulado(current);
            current = s6;
            futureString6 = plataforma.processarSimulado(current);
            current = s7;
            futureString7 = plataforma.processarSimulado(current);
            current = s8;
            futureString8 = plataforma.processarSimulado(current);
            current = s9;
            futureString9 = plataforma.processarSimulado(current);

        } catch (RuntimeException e) {
            System.out.printf("[%s]: %s%n",current, e.getMessage());
        }

        System.out.println(ComPattern.getOut(s0, futureString0, ini));
        System.out.println(ComPattern.getOut(s1, futureString1, ini));
        System.out.println(ComPattern.getOut(s2, futureString2, ini));
        System.out.println(ComPattern.getOut(s3, futureString3, ini));
        System.out.println(ComPattern.getOut(s4, futureString4, ini));
        System.out.println(ComPattern.getOut(s5, futureString5, ini));
        System.out.println(ComPattern.getOut(s6, futureString6, ini));
        System.out.println(ComPattern.getOut(s7, futureString7, ini));
        System.out.println(ComPattern.getOut(s8, futureString8, ini));
        System.out.println(ComPattern.getOut(s9, futureString9, ini));

        plataforma.shutdown();

    }

    private static String getOut(String texto, Future<String> textoFuturo, long ini) throws ExecutionException, InterruptedException {

        if(textoFuturo != null) {
            String textoGet = textoFuturo.get();
            return String.format("[%s]: Tempo de demora %d ms, resposta: %s",texto, System.currentTimeMillis() - ini, textoGet);
        }
        return String.format("[%s]: rejeitado", texto);


    }

}
