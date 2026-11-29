package com.pucrs.acmepolling.application.exception;

public class LocalidadeNotFoundException extends RuntimeException {

    public LocalidadeNotFoundException(String cep) {
        super("Localidade nao encontrada para o CEP: " + cep);
    }
}
