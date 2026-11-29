package com.pucrs.acmepolling.infrastructure.persistence.entity;

import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@DiscriminatorValue("2")
@Getter
@Setter
@NoArgsConstructor
public class GovernadorEntity extends CandidatoEntity {

    private String escolaridade;
}
