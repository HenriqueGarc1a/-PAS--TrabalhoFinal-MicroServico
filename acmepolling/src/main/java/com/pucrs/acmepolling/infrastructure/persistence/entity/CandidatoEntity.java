package com.pucrs.acmepolling.infrastructure.persistence.entity;

import com.pucrs.acmepolling.domain.enums.SituacaoCandidato;

import jakarta.persistence.Column;
import jakarta.persistence.DiscriminatorColumn;
import jakarta.persistence.DiscriminatorType;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.Inheritance;
import jakarta.persistence.InheritanceType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Candidato persistido com heranca SINGLE_TABLE: Presidente e Governador ficam na
 * mesma tabela, diferenciados pela coluna "tipo" (1 - Presidente, 2 - Governador),
 * seguindo o formato do CANDIDATOS.CSV.
 */
@Entity
@Table(name = "candidatos")
@Inheritance(strategy = InheritanceType.SINGLE_TABLE)
@DiscriminatorColumn(name = "tipo", discriminatorType = DiscriminatorType.INTEGER)
@Getter
@Setter
@NoArgsConstructor
public abstract class CandidatoEntity {

    @Id
    private Integer numero;

    private String nome;

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "codigo_partido")
    private PartidoEntity partido;

    /** CEP da localidade (a localidade em si vive no microsservico acmelocalidade). */
    private String cep;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private SituacaoCandidato situacao;
}
