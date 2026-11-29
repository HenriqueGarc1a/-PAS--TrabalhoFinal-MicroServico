package com.pucrs.acmepolling.infrastructure.persistence.gateway;

import java.util.List;

import com.pucrs.acmepolling.application.port.CandidatoGateway;
import com.pucrs.acmepolling.domain.model.Candidato;
import com.pucrs.acmepolling.domain.model.Governador;
import com.pucrs.acmepolling.domain.model.Partido;
import com.pucrs.acmepolling.domain.model.Presidente;
import com.pucrs.acmepolling.infrastructure.persistence.entity.CandidatoEntity;
import com.pucrs.acmepolling.infrastructure.persistence.entity.GovernadorEntity;
import com.pucrs.acmepolling.infrastructure.persistence.entity.PresidenteEntity;
import com.pucrs.acmepolling.infrastructure.persistence.repository.CandidatoRepository;

/** Adapter (Gateway) que converte entidades JPA em objetos de dominio. */
public class CandidatoGatewayImpl implements CandidatoGateway {

    private final CandidatoRepository repository;

    public CandidatoGatewayImpl(CandidatoRepository repository) {
        this.repository = repository;
    }

    @Override
    public List<Candidato> findAll() {
        return repository.findAll().stream()
                .map(CandidatoGatewayImpl::toDomain)
                .toList();
    }

    static Candidato toDomain(CandidatoEntity entity) {
        Partido partido = new Partido(entity.getPartido().getCodigo(), entity.getPartido().getNome());

        if (entity instanceof PresidenteEntity p) {
            return new Presidente(p.getNumero(), p.getNome(), partido, p.getCep(), p.getSituacao(),
                    p.getPatrimonio() == null ? 0.0 : p.getPatrimonio());
        }
        if (entity instanceof GovernadorEntity g) {
            return new Governador(g.getNumero(), g.getNome(), partido, g.getCep(), g.getSituacao(),
                    g.getEscolaridade());
        }
        throw new IllegalStateException("Tipo de candidato desconhecido: " + entity.getClass());
    }
}
