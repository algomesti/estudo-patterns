package com.algomes.patterns.retry.sempattern;

public class ApiPagamentoDireto {

    public String processar(String texto) throws InterruptedException {

        System.out.println("Chamou processar da Api de Pagamento Iniciando o processamento do pedido:  "+ texto + " ... ");
        Thread.sleep(500);
        throw new RuntimeException("Erro ao tentar processar o pedido " + texto);

    }

}
