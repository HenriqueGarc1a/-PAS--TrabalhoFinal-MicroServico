package com.pucrs.acmepolling.application.port;

import java.util.Optional;

import com.pucrs.acmepolling.domain.model.Localidade;

/**
 * Porta de saida para consulta de localidades. A implementacao consulta o
 * microsservico de localidade (acmelocalidade).
 */
public interface LocalidadeGateway {

    Optional<Localidade> getByCep(String cep);
}
