package com.pucrs.acmepolling.domain.enums;

public enum SituacaoCandidato {
    PRECANDIDATO,
    ELEGIVEL,
    INELEGIVEL,
    ELEITO,
    NAOELEITO,
    REMOVIDO;

    /**
     * Indica se o candidato pode ter votos contabilizados como validos na apuracao.
     * Apenas candidatos elegiveis recebem votos; ELEITO/NAOELEITO sao os estados
     * de um candidato elegivel apos a apuracao, portanto tambem sao considerados.
     */
    public boolean podeReceberVotos() {
        return this == ELEGIVEL || this == ELEITO || this == NAOELEITO;
    }
}
