package com.pucrs.acmepolling.domain.service;

import com.pucrs.acmepolling.domain.model.Partido;

public record ResultadoPartido(Partido partido, long votosValidos) {
}
