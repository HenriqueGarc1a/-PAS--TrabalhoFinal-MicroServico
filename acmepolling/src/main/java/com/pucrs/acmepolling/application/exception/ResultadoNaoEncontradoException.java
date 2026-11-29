package com.pucrs.acmepolling.application.exception;

/** Lancada quando a apuracao nao produz resultado (ex.: nenhum voto valido). */
public class ResultadoNaoEncontradoException extends RuntimeException {

    public ResultadoNaoEncontradoException(String mensagem) {
        super(mensagem);
    }
}
