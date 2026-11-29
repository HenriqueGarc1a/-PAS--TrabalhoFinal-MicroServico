package com.pucrs.acmepolling.infrastructure.adapter.controller.apuracao.response;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.pucrs.acmepolling.application.dto.apuracao.ApuracaoDtos.CandidatoVotosDto;
import com.pucrs.acmepolling.application.dto.apuracao.ApuracaoDtos.EleitoDto;
import com.pucrs.acmepolling.application.dto.apuracao.ApuracaoDtos.PartidoEleitosDto;
import com.pucrs.acmepolling.application.dto.apuracao.ApuracaoDtos.PartidoVotosDto;
import com.pucrs.acmepolling.application.dto.apuracao.ApuracaoDtos.VotacaoCandidatoDto;

/**
 * Formato JSON das respostas dos endpoints de apuracao (nomes conforme o enunciado).
 */
public final class ApuracaoResponses {

    private ApuracaoResponses() {
    }

    /** #5 {numero, nome, nome_partido, quantidade total de votos} */
    public record EleitoResponse(
            int numero,
            String nome,
            @JsonProperty("nome_partido") String nomePartido,
            @JsonProperty("quantidade_votos") long quantidadeVotos) {

        public static EleitoResponse from(EleitoDto dto) {
            return new EleitoResponse(dto.numero(), dto.nome(), dto.nomePartido(), dto.quantidadeVotos());
        }
    }

    /** #6 [{numero, nome, quantidade de votos validos, quantidade de votos invalidos}] */
    public record VotacaoCandidatoResponse(
            int numero,
            String nome,
            @JsonProperty("quantidade_votos_validos") long votosValidos,
            @JsonProperty("quantidade_votos_invalidos") long votosInvalidos) {

        public static VotacaoCandidatoResponse from(VotacaoCandidatoDto dto) {
            return new VotacaoCandidatoResponse(dto.numero(), dto.nome(), dto.votosValidos(), dto.votosInvalidos());
        }
    }

    /** #7 {codigo, nome_partido, quantidade de votos validos} */
    public record PartidoVotosResponse(
            int codigo,
            @JsonProperty("nome_partido") String nomePartido,
            @JsonProperty("quantidade_votos_validos") long votosValidos) {

        public static PartidoVotosResponse from(PartidoVotosDto dto) {
            return new PartidoVotosResponse(dto.codigo(), dto.nomePartido(), dto.votosValidos());
        }
    }

    /** #8 {codigo, nome_partido, [{numero, nome, quantidade de votos}, ...]} */
    public record PartidoEleitosResponse(
            int codigo,
            @JsonProperty("nome_partido") String nomePartido,
            List<CandidatoVotosResponse> eleitos) {

        public static PartidoEleitosResponse from(PartidoEleitosDto dto) {
            return new PartidoEleitosResponse(dto.codigo(), dto.nomePartido(),
                    dto.eleitos().stream().map(CandidatoVotosResponse::from).toList());
        }
    }

    public record CandidatoVotosResponse(
            int numero,
            String nome,
            @JsonProperty("quantidade_votos") long quantidadeVotos) {

        public static CandidatoVotosResponse from(CandidatoVotosDto dto) {
            return new CandidatoVotosResponse(dto.numero(), dto.nome(), dto.quantidadeVotos());
        }
    }
}
