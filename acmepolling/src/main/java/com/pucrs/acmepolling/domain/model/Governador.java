package com.pucrs.acmepolling.domain.model;

import com.pucrs.acmepolling.domain.enums.SituacaoCandidato;

public class Governador extends Candidato {

    private final String escolaridade;

    public Governador(int numero, String nome, Partido partido, String cep,
                      SituacaoCandidato situacao, String escolaridade) {
        super(numero, nome, partido, cep, situacao);
        this.escolaridade = escolaridade;
    }

    public String getEscolaridade() {
        return escolaridade;
    }

    @Override
    public String getDescricao() {
        return "Governador " + getNome() + " (" + getNumero() + ") - escolaridade: " + escolaridade;
    }
}
