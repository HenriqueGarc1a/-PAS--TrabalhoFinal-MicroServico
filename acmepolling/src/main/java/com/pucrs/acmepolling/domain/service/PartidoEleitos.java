package com.pucrs.acmepolling.domain.service;

import java.util.List;

import com.pucrs.acmepolling.domain.model.Partido;

public record PartidoEleitos(Partido partido, List<ResultadoCandidato> eleitos) {
}
