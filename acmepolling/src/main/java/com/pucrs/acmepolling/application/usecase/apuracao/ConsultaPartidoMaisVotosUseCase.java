package com.pucrs.acmepolling.application.usecase.apuracao;

import com.pucrs.acmepolling.application.dto.apuracao.ApuracaoDtos.PartidoVotosDto;
import com.pucrs.acmepolling.application.exception.ResultadoNaoEncontradoException;

/** Endpoint #7 - consulta o partido com mais votos validos. */
public class ConsultaPartidoMaisVotosUseCase {

    private final ApuracaoFactory apuracaoFactory;

    public ConsultaPartidoMaisVotosUseCase(ApuracaoFactory apuracaoFactory) {
        this.apuracaoFactory = apuracaoFactory;
    }

    public PartidoVotosDto execute() {
        return apuracaoFactory.criar().partidoMaisVotos()
                .map(r -> new PartidoVotosDto(r.partido().codigo(), r.partido().nome(), r.votosValidos()))
                .orElseThrow(() -> new ResultadoNaoEncontradoException(
                        "Nenhum partido com candidatos cadastrados"));
    }
}
