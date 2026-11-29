package com.pucrs.acmepolling.application.usecase.apuracao;

import com.pucrs.acmepolling.application.dto.apuracao.ApuracaoDtos.CandidatoVotosDto;
import com.pucrs.acmepolling.application.dto.apuracao.ApuracaoDtos.PartidoEleitosDto;
import com.pucrs.acmepolling.application.exception.ResultadoNaoEncontradoException;

/** Endpoint #8 - consulta o partido com mais candidatos eleitos. */
public class ConsultaPartidoMaisEleitosUseCase {

    private final ApuracaoFactory apuracaoFactory;

    public ConsultaPartidoMaisEleitosUseCase(ApuracaoFactory apuracaoFactory) {
        this.apuracaoFactory = apuracaoFactory;
    }

    public PartidoEleitosDto execute() {
        return apuracaoFactory.criar().partidoMaisEleitos()
                .map(p -> new PartidoEleitosDto(
                        p.partido().codigo(),
                        p.partido().nome(),
                        p.eleitos().stream()
                                .map(r -> new CandidatoVotosDto(
                                        r.candidato().getNumero(),
                                        r.candidato().getNome(),
                                        r.votosValidos()))
                                .toList()))
                .orElseThrow(() -> new ResultadoNaoEncontradoException("Nenhum candidato eleito"));
    }
}
