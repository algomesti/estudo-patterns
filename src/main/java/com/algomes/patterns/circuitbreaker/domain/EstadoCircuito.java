package com.algomes.patterns.circuitbreaker.domain;

public enum EstadoCircuito {

    CLOSED,    // funcionando — chamadas passam normalmente
    OPEN,      // muitas falhas — chamadas rejeitadas imediatamente (fail fast)
    HALF_OPEN  // testando recuperação — uma chamada de teste passa

}
