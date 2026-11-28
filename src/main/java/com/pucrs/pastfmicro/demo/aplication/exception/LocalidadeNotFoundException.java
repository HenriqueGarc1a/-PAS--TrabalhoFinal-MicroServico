package com.pucrs.pastfmicro.demo.aplication.exception;

public class LocalidadeNotFoundException extends RuntimeException {

    public LocalidadeNotFoundException(String cep) {
        super("Localidade não encontrada para o CEP: " + cep);
    }
}
