package com.algomes.patterns.strategy.infrastructure;

import com.algomes.patterns.strategy.domain.EstrategiaFrete;

public class FreteSedex implements EstrategiaFrete {

    @Override
    public double calcularFrete(double peso) {
        return peso * 9.0 + 10.0;
    }

}
