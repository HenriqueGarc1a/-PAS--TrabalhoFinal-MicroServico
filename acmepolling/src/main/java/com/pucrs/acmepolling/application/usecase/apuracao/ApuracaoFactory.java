package com.pucrs.acmepolling.application.usecase.apuracao;

import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;

import com.pucrs.acmepolling.application.exception.LocalidadeNotFoundException;
import com.pucrs.acmepolling.application.port.CandidatoGateway;
import com.pucrs.acmepolling.application.port.LocalidadeGateway;
import com.pucrs.acmepolling.application.port.VotoGateway;
import com.pucrs.acmepolling.domain.model.Candidato;
import com.pucrs.acmepolling.domain.model.Localidade;
import com.pucrs.acmepolling.domain.model.Voto;
import com.pucrs.acmepolling.domain.service.Apuracao;

/**
 * Factory que monta o servico de dominio {@link Apuracao} a partir das portas de
 * saida (candidatos e votos vem do banco; localidades vem do microsservico).
 */
public class ApuracaoFactory {

    private final CandidatoGateway candidatoGateway;
    private final VotoGateway votoGateway;
    private final LocalidadeGateway localidadeGateway;

    public ApuracaoFactory(CandidatoGateway candidatoGateway, VotoGateway votoGateway,
                           LocalidadeGateway localidadeGateway) {
        this.candidatoGateway = candidatoGateway;
        this.votoGateway = votoGateway;
        this.localidadeGateway = localidadeGateway;
    }

    public Apuracao criar() {
        List<Candidato> candidatos = candidatoGateway.findAll();
        List<Voto> votos = votoGateway.findAll();

        List<Localidade> localidades = Stream.concat(
                        candidatos.stream().map(Candidato::getCep),
                        votos.stream().map(Voto::cep))
                .distinct()
                .map(localidadeGateway::getByCep)
                .flatMap(Optional::stream)
                .toList();

        return new Apuracao(candidatos, localidades, votos);
    }

    public Localidade buscarLocalidade(String cep) {
        return localidadeGateway.getByCep(cep)
                .orElseThrow(() -> new LocalidadeNotFoundException(cep));
    }
}
