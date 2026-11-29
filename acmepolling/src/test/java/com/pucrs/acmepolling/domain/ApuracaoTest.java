package com.pucrs.acmepolling.domain;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.junit.jupiter.api.Test;

import com.pucrs.acmepolling.domain.enums.SituacaoCandidato;
import com.pucrs.acmepolling.domain.enums.TipoLocalidade;
import com.pucrs.acmepolling.domain.model.Candidato;
import com.pucrs.acmepolling.domain.model.Governador;
import com.pucrs.acmepolling.domain.model.Localidade;
import com.pucrs.acmepolling.domain.model.Partido;
import com.pucrs.acmepolling.domain.model.Presidente;
import com.pucrs.acmepolling.domain.model.Voto;
import com.pucrs.acmepolling.domain.service.Apuracao;
import com.pucrs.acmepolling.domain.service.PartidoEleitos;
import com.pucrs.acmepolling.domain.service.ResultadoCandidato;

/** Testes unitarios das regras de negocio da apuracao (sem Spring). */
class ApuracaoTest {

    private static final String BR = "00000-00";
    private static final String RS = "11111-11";

    private final Partido p12 = new Partido(12, "Partido 12");
    private final Partido p23 = new Partido(23, "Partido 23");

    private final Localidade brasil = new Localidade(BR, "Brasil", 1000, TipoLocalidade.NACIONAL);
    private final Localidade rs = new Localidade(RS, "Rio Grande do Sul", 1000, TipoLocalidade.ESTADUAL);

    private Candidato presidente(int numero, Partido partido, SituacaoCandidato situacao) {
        return new Presidente(numero, "Presidente " + numero, partido, BR, situacao, 1000.0);
    }

    private Candidato governador(int numero, Partido partido) {
        return new Governador(numero, "Governador " + numero, partido, RS, SituacaoCandidato.ELEGIVEL, "Graduacao");
    }

    private Apuracao apuracao(List<Candidato> candidatos, List<Voto> votos) {
        return new Apuracao(candidatos, List.of(brasil, rs), votos);
    }

    @Test
    void votoDentroDoHorarioParaCandidatoElegivelDaLocalidadeEhValido() {
        Voto voto = new Voto(1, 9, 12, BR);
        Apuracao apuracao = apuracao(List.of(presidente(12, p12, SituacaoCandidato.ELEGIVEL)), List.of(voto));

        assertTrue(apuracao.isValido(voto));
    }

    @Test
    void votoForaDoHorarioEhInvalido() {
        Voto antes = new Voto(1, 7, 12, BR);
        Voto depois = new Voto(2, 18, 12, BR);
        Voto limiteInicio = new Voto(3, 8, 12, BR);
        Voto limiteFim = new Voto(4, 17, 12, BR);
        Apuracao apuracao = apuracao(List.of(presidente(12, p12, SituacaoCandidato.ELEGIVEL)),
                List.of(antes, depois, limiteInicio, limiteFim));

        assertFalse(apuracao.isValido(antes));
        assertFalse(apuracao.isValido(depois));
        assertTrue(apuracao.isValido(limiteInicio));
        assertTrue(apuracao.isValido(limiteFim));
    }

    @Test
    void votoEmNumeroInexistenteEhInvalido() {
        Voto voto = new Voto(1, 9, 999, BR);
        Apuracao apuracao = apuracao(List.of(presidente(12, p12, SituacaoCandidato.ELEGIVEL)), List.of(voto));

        assertFalse(apuracao.isValido(voto));
    }

    @Test
    void votoEmCandidatoDeOutraLocalidadeEhInvalido() {
        Voto voto = new Voto(1, 9, 123, BR); // 123 e governador do RS
        Apuracao apuracao = apuracao(List.of(governador(123, p12)), List.of(voto));

        assertFalse(apuracao.isValido(voto));
        assertEquals(1, apuracao.resultado(governador(123, p12)).votosInvalidos());
    }

    @Test
    void votoEmCandidatoNaoElegivelEhInvalido() {
        Voto v1 = new Voto(1, 9, 12, BR);
        Voto v2 = new Voto(2, 9, 23, BR);
        Voto v3 = new Voto(3, 9, 34, BR);
        Apuracao apuracao = apuracao(List.of(
                        presidente(12, p12, SituacaoCandidato.INELEGIVEL),
                        presidente(23, p23, SituacaoCandidato.PRECANDIDATO),
                        presidente(34, p23, SituacaoCandidato.REMOVIDO)),
                List.of(v1, v2, v3));

        assertFalse(apuracao.isValido(v1));
        assertFalse(apuracao.isValido(v2));
        assertFalse(apuracao.isValido(v3));
    }

    @Test
    void votosQueExcedemAQuantidadeDeEleitoresSaoInvalidos() {
        Localidade pequena = new Localidade(BR, "Brasil", 2, TipoLocalidade.NACIONAL);
        Voto v1 = new Voto(1, 9, 12, BR);
        Voto v2 = new Voto(2, 10, 12, BR);
        Voto v3 = new Voto(3, 11, 12, BR); // terceiro voto com apenas 2 eleitores
        Apuracao apuracao = new Apuracao(List.of(presidente(12, p12, SituacaoCandidato.ELEGIVEL)),
                List.of(pequena), List.of(v3, v1, v2));

        assertTrue(apuracao.isValido(v1));
        assertTrue(apuracao.isValido(v2));
        assertFalse(apuracao.isValido(v3));
    }

    @Test
    void eleitoEhQuemTemMaisVotosValidos() {
        Apuracao apuracao = apuracao(
                List.of(presidente(12, p12, SituacaoCandidato.ELEGIVEL), presidente(23, p23, SituacaoCandidato.ELEGIVEL)),
                List.of(new Voto(1, 9, 12, BR), new Voto(2, 10, 23, BR), new Voto(3, 11, 23, BR)));

        ResultadoCandidato eleito = apuracao.eleito(BR).orElseThrow();
        assertEquals(23, eleito.candidato().getNumero());
        assertEquals(2, eleito.votosValidos());
    }

    @Test
    void empateVenceQuemTeveOUltimoVotoMaisCedo() {
        Apuracao apuracao = apuracao(
                List.of(presidente(12, p12, SituacaoCandidato.ELEGIVEL), presidente(23, p23, SituacaoCandidato.ELEGIVEL)),
                List.of(new Voto(1, 9, 12, BR), new Voto(2, 15, 12, BR),
                        new Voto(3, 10, 23, BR), new Voto(4, 11, 23, BR)));

        assertEquals(23, apuracao.eleito(BR).orElseThrow().candidato().getNumero());
    }

    @Test
    void candidatoInelegivelNaoEhEleitoMesmoComVotos() {
        Apuracao apuracao = apuracao(List.of(presidente(12, p12, SituacaoCandidato.INELEGIVEL)),
                List.of(new Voto(1, 9, 12, BR)));

        assertTrue(apuracao.eleito(BR).isEmpty());
    }

    @Test
    void partidoMaisVotosSomaVotosValidosDeTodosOsCandidatos() {
        Apuracao apuracao = apuracao(
                List.of(presidente(12, p12, SituacaoCandidato.ELEGIVEL), presidente(23, p23, SituacaoCandidato.ELEGIVEL),
                        governador(123, p12)),
                List.of(new Voto(1, 9, 12, BR), new Voto(2, 9, 23, BR), new Voto(3, 9, 23, BR),
                        new Voto(4, 9, 123, RS), new Voto(5, 9, 123, RS), new Voto(6, 20, 23, BR)));

        var partido = apuracao.partidoMaisVotos().orElseThrow();
        assertEquals(12, partido.partido().codigo());
        assertEquals(3, partido.votosValidos());
    }

    @Test
    void partidoMaisEleitosEmpateConsideraEleitoMaisCedo() {
        // P12 elege presidente (ultimo voto 14h); P23 elege governador (ultimo voto 10h) -> P23
        Apuracao apuracao = apuracao(
                List.of(presidente(12, p12, SituacaoCandidato.ELEGIVEL), governador(234, p23)),
                List.of(new Voto(1, 14, 12, BR), new Voto(2, 10, 234, RS)));

        PartidoEleitos resultado = apuracao.partidoMaisEleitos().orElseThrow();
        assertEquals(23, resultado.partido().codigo());
        assertEquals(1, resultado.eleitos().size());
        assertEquals(234, resultado.eleitos().get(0).candidato().getNumero());
    }

    @Test
    void partidoMaisEleitosRetornaListaDeEleitos() {
        Apuracao apuracao = apuracao(
                List.of(presidente(12, p12, SituacaoCandidato.ELEGIVEL), governador(123, p12),
                        governador(234, p23)),
                List.of(new Voto(1, 9, 12, BR), new Voto(2, 10, 123, RS), new Voto(3, 9, 123, RS),
                        new Voto(4, 9, 234, RS)));

        PartidoEleitos resultado = apuracao.partidoMaisEleitos().orElseThrow();
        assertEquals(12, resultado.partido().codigo());
        assertEquals(List.of(12, 123),
                resultado.eleitos().stream().map(r -> r.candidato().getNumero()).toList());
    }
}
