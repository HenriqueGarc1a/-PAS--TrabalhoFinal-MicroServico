package com.pucrs.acmepolling.application.port;

import java.util.List;

import com.pucrs.acmepolling.domain.model.Voto;

public interface VotoGateway {

    List<Voto> findAll();
}
