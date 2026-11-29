package com.pucrs.acmepolling.application.dto.apuracao;

import java.util.List;

/**
 * DTOs de saida dos casos de uso de apuracao (independentes do formato HTTP).
 */
public final class ApuracaoDtos {

    private ApuracaoDtos() {
    }

    /** #5 - candidato eleito. */
    public record EleitoDto(int numero, String nome, String nomePartido, long quantidadeVotos) {
    }

    /** #6 - votacao de um candidato da localidade. */
    public record VotacaoCandidatoDto(int numero, String nome, long votosValidos, long votosInvalidos) {
    }

    /** #7 - partido com mais votos validos. */
    public record PartidoVotosDto(int codigo, String nomePartido, long votosValidos) {
    }

    /** #8 - partido com mais eleitos. */
    public record PartidoEleitosDto(int codigo, String nomePartido, List<CandidatoVotosDto> eleitos) {
    }

    public record CandidatoVotosDto(int numero, String nome, long quantidadeVotos) {
    }
}
