package com.pucrs.acmepolling.infrastructure.persistence.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.pucrs.acmepolling.infrastructure.persistence.entity.PartidoEntity;

public interface PartidoRepository extends JpaRepository<PartidoEntity, Integer> {
}
