package com.algomes.patterns.strategy.infrastructure;

import com.algomes.patterns.strategy.domain.EstrategiaFrete;

public class FreteCorreios implements EstrategiaFrete {

    @Override
    public double calcularFrete(double peso) {
        return peso * 5.0;
    }

}

