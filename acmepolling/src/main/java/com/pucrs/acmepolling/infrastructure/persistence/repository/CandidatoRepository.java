package com.pucrs.acmepolling.infrastructure.persistence.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.pucrs.acmepolling.infrastructure.persistence.entity.CandidatoEntity;

public interface CandidatoRepository extends JpaRepository<CandidatoEntity, Integer> {
}
