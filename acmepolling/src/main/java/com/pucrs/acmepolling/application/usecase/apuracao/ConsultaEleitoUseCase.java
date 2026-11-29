package com.pucrs.acmepolling.application.usecase.apuracao;

import com.pucrs.acmepolling.application.dto.apuracao.ApuracaoDtos.EleitoDto;
import com.pucrs.acmepolling.application.exception.ResultadoNaoEncontradoException;

/** Endpoint #5 - consulta o candidato eleito de uma localidade. */
public class ConsultaEleitoUseCase {

    private final ApuracaoFactory apuracaoFactory;

    public ConsultaEleitoUseCase(ApuracaoFactory apuracaoFactory) {
        this.apuracaoFactory = apuracaoFactory;
    }

    public EleitoDto execute(String cep) {
        apuracaoFactory.buscarLocalidade(cep); // valida se a localidade existe

        return apuracaoFactory.criar().eleito(cep)
                .map(r -> new EleitoDto(
                        r.candidato().getNumero(),
                        r.candidato().getNome(),
                        r.candidato().getPartido().nome(),
                        r.votosValidos()))
                .orElseThrow(() -> new ResultadoNaoEncontradoException(
                        "Nenhum candidato eleito para o CEP: " + cep));
    }
}
