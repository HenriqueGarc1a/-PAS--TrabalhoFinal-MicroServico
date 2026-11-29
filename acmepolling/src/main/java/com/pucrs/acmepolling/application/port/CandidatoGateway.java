package com.pucrs.acmepolling.application.port;

import java.util.List;

import com.pucrs.acmepolling.domain.model.Candidato;

public interface CandidatoGateway {

    List<Candidato> findAll();
}
