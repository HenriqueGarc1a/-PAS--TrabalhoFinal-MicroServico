package com.pucrs.acmepolling.infrastructure.adapter.localidade;

import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import com.fasterxml.jackson.annotation.JsonAlias;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.pucrs.acmepolling.application.port.LocalidadeGateway;
import com.pucrs.acmepolling.domain.enums.TipoLocalidade;
import com.pucrs.acmepolling.domain.model.Localidade;

/**
 * Adapter que implementa a porta {@link LocalidadeGateway} consultando o
 * microsservico acmelocalidade via HTTP:
 * GET {acmelocalidade.url}/consultalocalidade/{cep}
 */
public class LocalidadeHttpGateway implements LocalidadeGateway {

    private final RestClient restClient;
    /** Cache simples: localidades nao mudam durante a execucao. */
    private final Map<String, Localidade> cache = new ConcurrentHashMap<>();

    public LocalidadeHttpGateway(String baseUrl) {
        this.restClient = RestClient.create(baseUrl);
    }

    @Override
    public Optional<Localidade> getByCep(String cep) {
        Localidade emCache = cache.get(cep);
        if (emCache != null) {
            return Optional.of(emCache);
        }
        try {
            LocalidadeResponse resposta = restClient.get()
                    .uri("/consultalocalidade/{cep}", cep)
                    .retrieve()
                    .body(LocalidadeResponse.class);

            if (resposta == null || resposta.cep() == null) {
                return Optional.empty();
            }
            Localidade localidade = resposta.toDomain();
            cache.put(cep, localidade);
            return Optional.of(localidade);
        } catch (HttpClientErrorException.NotFound e) {
            return Optional.empty(); // microsservico respondeu 404: CEP inexistente
        } catch (RestClientException e) {
            throw new IllegalStateException("Falha ao consultar o microsservico de localidade: " + e.getMessage(), e);
        }
    }

    /** Aceita tanto o formato do enunciado (snake_case) quanto camelCase. */
    @JsonIgnoreProperties(ignoreUnknown = true)
    record LocalidadeResponse(
            String cep,
            @JsonAlias({"nome_localidade", "nomeLocalidade"}) String nome,
            @JsonAlias({"quantidade_eleitores", "quantidadeEleitores"}) long qtdEleitores,
            @JsonAlias({"tipo_localidade", "tipoLocalidade"}) TipoLocalidade tipo) {

        Localidade toDomain() {
            return new Localidade(cep, nome, qtdEleitores, tipo);
        }
    }
}
