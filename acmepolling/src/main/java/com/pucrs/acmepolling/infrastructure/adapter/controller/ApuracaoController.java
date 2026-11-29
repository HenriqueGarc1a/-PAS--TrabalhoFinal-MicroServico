package com.pucrs.acmepolling.infrastructure.adapter.controller;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.pucrs.acmepolling.application.usecase.apuracao.ConsultaEleitoUseCase;
import com.pucrs.acmepolling.application.usecase.apuracao.ConsultaLocalidadeUseCase;
import com.pucrs.acmepolling.application.usecase.apuracao.ConsultaPartidoMaisEleitosUseCase;
import com.pucrs.acmepolling.application.usecase.apuracao.ConsultaPartidoMaisVotosUseCase;
import com.pucrs.acmepolling.infrastructure.adapter.controller.apuracao.response.ApuracaoResponses.EleitoResponse;
import com.pucrs.acmepolling.infrastructure.adapter.controller.apuracao.response.ApuracaoResponses.PartidoEleitosResponse;
import com.pucrs.acmepolling.infrastructure.adapter.controller.apuracao.response.ApuracaoResponses.PartidoVotosResponse;
import com.pucrs.acmepolling.infrastructure.adapter.controller.apuracao.response.ApuracaoResponses.VotacaoCandidatoResponse;

/**
 * Endpoints de apuracao (#5 a #8 do enunciado).
 * Rota base: /acmepolling/apuracao
 */
@RestController
@RequestMapping("/apuracao")
public class ApuracaoController {

    private final ConsultaEleitoUseCase consultaEleito;
    private final ConsultaLocalidadeUseCase consultaLocalidade;
    private final ConsultaPartidoMaisVotosUseCase consultaPartidoMaisVotos;
    private final ConsultaPartidoMaisEleitosUseCase consultaPartidoMaisEleitos;

    public ApuracaoController(ConsultaEleitoUseCase consultaEleito,
                              ConsultaLocalidadeUseCase consultaLocalidade,
                              ConsultaPartidoMaisVotosUseCase consultaPartidoMaisVotos,
                              ConsultaPartidoMaisEleitosUseCase consultaPartidoMaisEleitos) {
        this.consultaEleito = consultaEleito;
        this.consultaLocalidade = consultaLocalidade;
        this.consultaPartidoMaisVotos = consultaPartidoMaisVotos;
        this.consultaPartidoMaisEleitos = consultaPartidoMaisEleitos;
    }

    /** #5 GET /apuracao/consultaeleito?cep=11111-11 */
    @GetMapping("/consultaeleito")
    public EleitoResponse consultaEleito(@RequestParam String cep) {
        return EleitoResponse.from(consultaEleito.execute(cep));
    }

    /** #6 GET /apuracao/consultalocalidade?cep=11111-11 */
    @GetMapping("/consultalocalidade")
    public List<VotacaoCandidatoResponse> consultaLocalidade(@RequestParam String cep) {
        return consultaLocalidade.execute(cep).stream()
                .map(VotacaoCandidatoResponse::from)
                .toList();
    }

    /** #7 GET /apuracao/consultapartidomaisvotos */
    @GetMapping("/consultapartidomaisvotos")
    public PartidoVotosResponse consultaPartidoMaisVotos() {
        return PartidoVotosResponse.from(consultaPartidoMaisVotos.execute());
    }

    /** #8 GET /apuracao/consultapartidomaiseleitos */
    @GetMapping("/consultapartidomaiseleitos")
    public PartidoEleitosResponse consultaPartidoMaisEleitos() {
        return PartidoEleitosResponse.from(consultaPartidoMaisEleitos.execute());
    }
}
