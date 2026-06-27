package com.algomes.patterns.circuitbreaker.domain;


import java.util.function.Supplier;

public class CircuitBreaker {

    private EstadoCircuito estado = EstadoCircuito.CLOSED;
    private int falhasConsecutivas = 0;

    private final int limiteFalhas;
    private final long tempoRecuperacaoMs;
    private long momentoAbertura;

    public CircuitBreaker(int limiteFalhas, long tempoRecuperacaoMs) {
        this.limiteFalhas = limiteFalhas;
        this.tempoRecuperacaoMs = tempoRecuperacaoMs;
    }

    public String executar(Supplier<String> chamada) {
        if (estado == EstadoCircuito.OPEN) {
            long decorrido = System.currentTimeMillis() - momentoAbertura;
            if (decorrido >= tempoRecuperacaoMs) {
                transicionarPara(EstadoCircuito.HALF_OPEN);
            } else {
                long restante = (tempoRecuperacaoMs - decorrido) / 1000;
                throw new RuntimeException(
                        "Circuit OPEN — chamada bloqueada. Nova tentativa em ~" + restante + "s");
            }
        }

        try {
            String resultado = chamada.get();
            onSucesso();
            return resultado;
        } catch (Exception e) {
            onFalha();
            throw new RuntimeException(e.getMessage());
        }
    }

    private void onSucesso() {
        falhasConsecutivas = 0;
        transicionarPara(EstadoCircuito.CLOSED);
    }

    private void onFalha() {
        falhasConsecutivas++;
        if (estado == EstadoCircuito.HALF_OPEN || falhasConsecutivas >= limiteFalhas) {
            momentoAbertura = System.currentTimeMillis();
            transicionarPara(EstadoCircuito.OPEN);
        }
    }

    private void transicionarPara(EstadoCircuito novo) {
        if (this.estado != novo) {
            System.out.println("  [CircuitBreaker] " + this.estado + " → " + novo);
            this.estado = novo;
        }
    }

    public EstadoCircuito getEstado() {
        return estado;
    }

}
