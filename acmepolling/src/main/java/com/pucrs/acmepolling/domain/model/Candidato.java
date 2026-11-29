package com.pucrs.acmepolling.domain.model;

import com.pucrs.acmepolling.domain.enums.SituacaoCandidato;

public abstract class Candidato {

    private final int numero;
    private final String nome;
    private final Partido partido;
    private final String cep;
    private SituacaoCandidato situacao;

    protected Candidato(int numero, String nome, Partido partido, String cep, SituacaoCandidato situacao) {
        this.numero = numero;
        this.nome = nome;
        this.partido = partido;
        this.cep = cep;
        this.situacao = situacao == null ? SituacaoCandidato.PRECANDIDATO : situacao;
    }

    public int getNumero() {
        return numero;
    }

    public String getNome() {
        return nome;
    }

    public Partido getPartido() {
        return partido;
    }

    public String getCep() {
        return cep;
    }

    public SituacaoCandidato getSituacao() {
        return situacao;
    }

    public void setSituacao(SituacaoCandidato situacao) {
        this.situacao = situacao;
    }

    public abstract String getDescricao();
}
