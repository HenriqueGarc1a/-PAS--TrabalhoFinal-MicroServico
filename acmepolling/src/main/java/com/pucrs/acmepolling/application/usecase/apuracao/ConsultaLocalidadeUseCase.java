package com.pucrs.acmepolling.application.usecase.apuracao;

import java.util.List;

import com.pucrs.acmepolling.application.dto.apuracao.ApuracaoDtos.VotacaoCandidatoDto;

/** Endpoint #6 - consulta a votacao dos candidatos de uma localidade. */
public class ConsultaLocalidadeUseCase {

    private final ApuracaoFactory apuracaoFactory;

    public ConsultaLocalidadeUseCase(ApuracaoFactory apuracaoFactory) {
        this.apuracaoFactory = apuracaoFactory;
    }

    public List<VotacaoCandidatoDto> execute(String cep) {
        apuracaoFactory.buscarLocalidade(cep); // valida se a localidade existe

        return apuracaoFactory.criar().resultadoLocalidade(cep).stream()
                .map(r -> new VotacaoCandidatoDto(
                        r.candidato().getNumero(),
                        r.candidato().getNome(),
                        r.votosValidos(),
                        r.votosInvalidos()))
                .toList();
    }
}
