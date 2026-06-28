package com.algomes.patterns.retry;

import com.algomes.patterns.retry.sempattern.ApiPagamentoDireto;

public class SemPattern {

    public static void main(String[] args) throws InterruptedException {

        ApiPagamentoDireto apiPagamentoDireto = new ApiPagamentoDireto();
        String texto1 =  SemPattern.processar("pedido de pagamento 1", apiPagamentoDireto, 5);
        String texto2 =  SemPattern.processar("pedido de pagamento 2", apiPagamentoDireto, 5);
        String texto3 =  SemPattern.processar("pedido de pagamento 3", apiPagamentoDireto, 4);
        String texto4 =  SemPattern.processar("pedido de pagamento 4", apiPagamentoDireto, 6);

        System.out.println(texto1);
        System.out.println(texto2);
        System.out.println(texto3);
        System.out.println(texto4);

    }

    private static String processar(String texto, ApiPagamentoDireto apiPagamentoDireto, int maxTentativas) throws InterruptedException {

        for (int i = 0; i < maxTentativas; i++) {

            try {
                return apiPagamentoDireto.processar(texto);
            } catch (Exception e) {
                System.out.println("Tentativa " + (i + 1) + " falhou — tentando novamente imediatamente...");
            }

        }
        return "FALHA: todas as " + maxTentativas + " tentativas esgotadas sem espera entre elas";

    }

}
