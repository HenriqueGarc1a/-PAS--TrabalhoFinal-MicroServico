package com.pucrs.acmepolling.domain.service;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

import com.pucrs.acmepolling.domain.model.Candidato;
import com.pucrs.acmepolling.domain.model.Localidade;
import com.pucrs.acmepolling.domain.model.Partido;
import com.pucrs.acmepolling.domain.model.Voto;
import com.pucrs.acmepolling.domain.service.ResultadoCandidato.VotoRef;

/**
 * Servico de dominio que concentra as regras de negocio da apuracao.
 * <p>
 * Classe Java pura (sem dependencia de framework), construida a partir dos
 * candidatos, localidades e votos, e capaz de responder as consultas de apuracao.
 * <p>
 * Um voto e INVALIDO se:
 * <ol>
 *   <li>estiver fora do periodo de votacao (entre 8h e 17h);</li>
 *   <li>o numero do candidato for invalido (candidato inexistente);</li>
 *   <li>o candidato votado for de outra localidade que nao a do voto;</li>
 *   <li>a quantidade de votos da localidade exceder a quantidade de eleitores
 *       (os votos excedentes, em ordem cronologica, sao invalidados);</li>
 *   <li>o candidato nao puder receber votos (nao elegivel).</li>
 * </ol>
 */
public class Apuracao {

    public static final int HORA_INICIO = 8;
    public static final int HORA_FIM = 17;

    private static final Comparator<Voto> ORDEM_CRONOLOGICA =
            Comparator.comparingInt(Voto::hora).thenComparingLong(Voto::id);

    private final Map<Integer, Candidato> candidatosPorNumero;
    private final Map<String, Localidade> localidadesPorCep;
    private final List<Voto> votos;
    private final Set<Long> idsVotosValidos;

    public Apuracao(Collection<? extends Candidato> candidatos,
                    Collection<Localidade> localidades,
                    Collection<Voto> votos) {
        this.candidatosPorNumero = candidatos.stream()
                .collect(Collectors.toMap(Candidato::getNumero, Function.identity(),
                        (a, b) -> a, LinkedHashMap::new));
        this.localidadesPorCep = localidades.stream()
                .collect(Collectors.toMap(Localidade::cep, Function.identity(), (a, b) -> a));
        this.votos = votos.stream().sorted(ORDEM_CRONOLOGICA).toList();
        this.idsVotosValidos = calcularVotosValidos();
    }

    // ------------------------------------------------------------------
    // Validacao de votos
    // ------------------------------------------------------------------

    private Set<Long> calcularVotosValidos() {
        Set<Long> validos = new HashSet<>();
        Map<String, Long> votosPorLocalidade = new HashMap<>();

        for (Voto voto : votos) { // ja em ordem cronologica
            long posicao = votosPorLocalidade.merge(voto.cep(), 1L, Long::sum);
            Localidade localidade = localidadesPorCep.get(voto.cep());
            boolean dentroDoLimiteDeEleitores = localidade != null && posicao <= localidade.qtdEleitores();

            if (dentroDoLimiteDeEleitores && atendeRegrasIndividuais(voto)) {
                validos.add(voto.id());
            }
        }
        return validos;
    }

    private boolean atendeRegrasIndividuais(Voto voto) {
        if (voto.hora() < HORA_INICIO || voto.hora() > HORA_FIM) {
            return false;
        }
        Candidato candidato = candidatosPorNumero.get(voto.numeroCandidato());
        if (candidato == null) {
            return false;
        }
        if (!Objects.equals(candidato.getCep(), voto.cep())) {
            return false;
        }
        return candidato.getSituacao().podeReceberVotos();
    }

    public boolean isValido(Voto voto) {
        return idsVotosValidos.contains(voto.id());
    }

    // ------------------------------------------------------------------
    // Consultas
    // ------------------------------------------------------------------

    /** Resultado de um candidato: votos validos, invalidos e ultimo voto valido. */
    public ResultadoCandidato resultado(Candidato candidato) {
        long validos = 0;
        long invalidos = 0;
        VotoRef ultimo = null;
        for (Voto voto : votos) {
            if (voto.numeroCandidato() != candidato.getNumero()) {
                continue;
            }
            if (isValido(voto)) {
                validos++;
                ultimo = new VotoRef(voto.hora(), voto.id()); // votos estao em ordem cronologica
            } else {
                invalidos++;
            }
        }
        return new ResultadoCandidato(candidato, validos, invalidos, ultimo);
    }

    /** Votacao de todos os candidatos de uma localidade, ordenada pela classificacao. */
    public List<ResultadoCandidato> resultadoLocalidade(String cep) {
        return candidatosPorNumero.values().stream()
                .filter(c -> Objects.equals(c.getCep(), cep))
                .map(this::resultado)
                .sorted(ResultadoCandidato.CLASSIFICACAO)
                .toList();
    }

    /**
     * Candidato eleito de uma localidade: o elegivel com a maioria dos votos validos.
     * Empate: vence quem teve o ultimo voto mais cedo.
     * Retorna vazio se nenhum candidato teve votos validos.
     */
    public Optional<ResultadoCandidato> eleito(String cep) {
        return resultadoLocalidade(cep).stream()
                .filter(r -> r.candidato().getSituacao().podeReceberVotos())
                .filter(r -> r.votosValidos() > 0)
                .min(ResultadoCandidato.CLASSIFICACAO);
    }

    /** Eleitos de todas as localidades que possuem candidatos. */
    public List<ResultadoCandidato> eleitos() {
        return candidatosPorNumero.values().stream()
                .map(Candidato::getCep)
                .distinct()
                .map(this::eleito)
                .flatMap(Optional::stream)
                .toList();
    }

    /** Partido com mais votos validos (empate: menor codigo). */
    public Optional<ResultadoPartido> partidoMaisVotos() {
        Map<Integer, Partido> partidos = new LinkedHashMap<>();
        Map<Integer, Long> votosPorPartido = new LinkedHashMap<>();

        for (Candidato candidato : candidatosPorNumero.values()) {
            Partido partido = candidato.getPartido();
            partidos.putIfAbsent(partido.codigo(), partido);
            votosPorPartido.merge(partido.codigo(), resultado(candidato).votosValidos(), Long::sum);
        }

        return votosPorPartido.entrySet().stream()
                .map(e -> new ResultadoPartido(partidos.get(e.getKey()), e.getValue()))
                .min(Comparator.comparingLong(ResultadoPartido::votosValidos).reversed()
                        .thenComparingInt(r -> r.partido().codigo()));
    }

    /**
     * Partido com mais candidatos eleitos. Empate: o que teve o candidato eleito
     * mais cedo (aquele cujo ultimo voto valido ocorreu mais cedo).
     */
    public Optional<PartidoEleitos> partidoMaisEleitos() {
        Map<Integer, List<ResultadoCandidato>> eleitosPorPartido = new LinkedHashMap<>();
        for (ResultadoCandidato eleito : eleitos()) {
            eleitosPorPartido
                    .computeIfAbsent(eleito.candidato().getPartido().codigo(), k -> new ArrayList<>())
                    .add(eleito);
        }

        Comparator<List<ResultadoCandidato>> porQuantidade =
                Comparator.comparingInt((List<ResultadoCandidato> l) -> l.size()).reversed();
        Comparator<List<ResultadoCandidato>> porEleitoMaisCedo =
                Comparator.comparing(Apuracao::eleitoMaisCedo);
        Comparator<List<ResultadoCandidato>> porCodigo =
                Comparator.comparingInt(l -> l.get(0).candidato().getPartido().codigo());

        return eleitosPorPartido.values().stream()
                .min(porQuantidade.thenComparing(porEleitoMaisCedo).thenComparing(porCodigo))
                .map(lista -> new PartidoEleitos(
                        lista.get(0).candidato().getPartido(),
                        lista.stream()
                                .sorted(Comparator.comparing(ResultadoCandidato::ultimoVotoValido))
                                .toList()));
    }

    private static VotoRef eleitoMaisCedo(List<ResultadoCandidato> eleitos) {
        return eleitos.stream()
                .map(ResultadoCandidato::ultimoVotoValido)
                .min(Comparator.naturalOrder())
                .orElseThrow();
    }
}
