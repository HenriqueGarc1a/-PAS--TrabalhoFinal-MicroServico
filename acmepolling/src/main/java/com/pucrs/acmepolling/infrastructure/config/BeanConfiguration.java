package com.pucrs.acmepolling.infrastructure.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.pucrs.acmepolling.application.port.CandidatoGateway;
import com.pucrs.acmepolling.application.port.LocalidadeGateway;
import com.pucrs.acmepolling.application.port.VotoGateway;
import com.pucrs.acmepolling.application.usecase.apuracao.ApuracaoFactory;
import com.pucrs.acmepolling.application.usecase.apuracao.ConsultaEleitoUseCase;
import com.pucrs.acmepolling.application.usecase.apuracao.ConsultaLocalidadeUseCase;
import com.pucrs.acmepolling.application.usecase.apuracao.ConsultaPartidoMaisEleitosUseCase;
import com.pucrs.acmepolling.application.usecase.apuracao.ConsultaPartidoMaisVotosUseCase;
import com.pucrs.acmepolling.infrastructure.adapter.localidade.LocalidadeHttpGateway;
import com.pucrs.acmepolling.infrastructure.persistence.gateway.CandidatoGatewayImpl;
import com.pucrs.acmepolling.infrastructure.persistence.gateway.VotoGatewayImpl;
import com.pucrs.acmepolling.infrastructure.persistence.repository.CandidatoRepository;
import com.pucrs.acmepolling.infrastructure.persistence.repository.VotoRepository;

/**
 * Composicao (injecao de dependencias): as camadas de dominio e aplicacao nao
 * conhecem o Spring; os objetos sao montados aqui, na camada de infraestrutura.
 */
@Configuration
public class BeanConfiguration {

    // ---- Gateways (adapters de saida) ----

    @Bean
    CandidatoGateway candidatoGateway(CandidatoRepository repository) {
        return new CandidatoGatewayImpl(repository);
    }

    @Bean
    VotoGateway votoGateway(VotoRepository repository) {
        return new VotoGatewayImpl(repository);
    }

    @Bean
    LocalidadeGateway localidadeGateway(@Value("${acmelocalidade.url}") String url) {
        return new LocalidadeHttpGateway(url);
    }

    // ---- Casos de uso de apuracao ----

    @Bean
    ApuracaoFactory apuracaoFactory(CandidatoGateway candidatoGateway, VotoGateway votoGateway,
                                    LocalidadeGateway localidadeGateway) {
        return new ApuracaoFactory(candidatoGateway, votoGateway, localidadeGateway);
    }

    @Bean
    ConsultaEleitoUseCase consultaEleitoUseCase(ApuracaoFactory factory) {
        return new ConsultaEleitoUseCase(factory);
    }

    @Bean
    ConsultaLocalidadeUseCase consultaLocalidadeUseCase(ApuracaoFactory factory) {
        return new ConsultaLocalidadeUseCase(factory);
    }

    @Bean
    ConsultaPartidoMaisVotosUseCase consultaPartidoMaisVotosUseCase(ApuracaoFactory factory) {
        return new ConsultaPartidoMaisVotosUseCase(factory);
    }

    @Bean
    ConsultaPartidoMaisEleitosUseCase consultaPartidoMaisEleitosUseCase(ApuracaoFactory factory) {
        return new ConsultaPartidoMaisEleitosUseCase(factory);
    }
}
