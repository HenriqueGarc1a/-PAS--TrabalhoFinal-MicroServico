package com.pucrs.acmepolling.infrastructure.persistence.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Voto persistido. O numero do candidato e o CEP sao colunas simples (sem FK)
 * porque um voto pode ser invalido (candidato inexistente / outra localidade) e
 * mesmo assim precisa ser armazenado para a contagem de votos invalidos.
 */
@Entity
@Table(name = "votos")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class VotoEntity {

    @Id
    private Long id;

    private Integer hora;

    @Column(name = "numero_candidato")
    private Integer numeroCandidato;

    private String cep;
}
