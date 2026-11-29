package com.pucrs.acmepolling.domain.model;

import com.pucrs.acmepolling.domain.enums.SituacaoCandidato;

public class Presidente extends Candidato {

    private final double patrimonio;

    public Presidente(int numero, String nome, Partido partido, String cep,
                      SituacaoCandidato situacao, double patrimonio) {
        super(numero, nome, partido, cep, situacao);
        this.patrimonio = patrimonio;
    }

    public double getPatrimonio() {
        return patrimonio;
    }

    @Override
    public String getDescricao() {
        return "Presidente " + getNome() + " (" + getNumero() + ") - patrimonio: " + patrimonio;
    }
}
