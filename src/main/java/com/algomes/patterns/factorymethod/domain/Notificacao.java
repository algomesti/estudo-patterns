package com.algomes.patterns.factorymethod.domain;

public interface Notificacao {

    void enviar(String message);
    String getTipo();

}
