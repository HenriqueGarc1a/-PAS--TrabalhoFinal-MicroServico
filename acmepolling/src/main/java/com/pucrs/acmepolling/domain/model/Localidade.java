package com.pucrs.acmepolling.domain.model;

import com.pucrs.acmepolling.domain.enums.TipoLocalidade;

public record Localidade(String cep, String nome, long qtdEleitores, TipoLocalidade tipo) {
}
