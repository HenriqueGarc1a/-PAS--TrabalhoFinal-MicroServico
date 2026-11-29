package com.pucrs.acmepolling.domain.model;

/**
 * Voto registrado. O numero do candidato e o CEP sao guardados "crus" porque um
 * voto pode referenciar um candidato inexistente ou de outra localidade: nesse
 * caso ele e armazenado, mas considerado invalido na apuracao.
 */
public record Voto(long id, int hora, int numeroCandidato, String cep) {
}
