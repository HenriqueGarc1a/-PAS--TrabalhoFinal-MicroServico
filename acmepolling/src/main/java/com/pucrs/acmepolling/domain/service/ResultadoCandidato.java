package com.pucrs.acmepolling.domain.service;

import java.util.Comparator;

import com.pucrs.acmepolling.domain.model.Candidato;

/**
 * Resultado da apuracao de um candidato.
 *
 * @param ultimoVotoValido ultimo voto valido recebido (null se nao recebeu votos validos);
 *                         usado como criterio de desempate.
 */
public record ResultadoCandidato(
        Candidato candidato,
        long votosValidos,
        long votosInvalidos,
        VotoRef ultimoVotoValido
) {

    /** Referencia minima de um voto para fins de ordenacao temporal (hora, depois id). */
    public record VotoRef(int hora, long id) implements Comparable<VotoRef> {

        private static final Comparator<VotoRef> ORDEM =
                Comparator.comparingInt(VotoRef::hora).thenComparingLong(VotoRef::id);

        @Override
        public int compareTo(VotoRef outro) {
            return ORDEM.compare(this, outro);
        }
    }

    /**
     * Ordem de classificacao: mais votos validos primeiro; em caso de empate,
     * vence quem teve o ultimo voto mais cedo; por fim, menor numero (deterministico).
     */
    public static final Comparator<ResultadoCandidato> CLASSIFICACAO =
            Comparator.comparingLong(ResultadoCandidato::votosValidos).reversed()
                    .thenComparing(ResultadoCandidato::ultimoVotoValido,
                            Comparator.nullsLast(Comparator.naturalOrder()))
                    .thenComparingInt(r -> r.candidato().getNumero());
}
