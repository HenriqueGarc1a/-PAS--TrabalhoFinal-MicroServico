package com.pucrs.acmepolling.infrastructure.persistence.gateway;

import java.util.List;

import com.pucrs.acmepolling.application.port.VotoGateway;
import com.pucrs.acmepolling.domain.model.Voto;
import com.pucrs.acmepolling.infrastructure.persistence.repository.VotoRepository;

public class VotoGatewayImpl implements VotoGateway {

    private final VotoRepository repository;

    public VotoGatewayImpl(VotoRepository repository) {
        this.repository = repository;
    }

    @Override
    public List<Voto> findAll() {
        return repository.findAll().stream()
                .map(e -> new Voto(e.getId(), e.getHora(), e.getNumeroCandidato(), e.getCep()))
                .toList();
    }
}
