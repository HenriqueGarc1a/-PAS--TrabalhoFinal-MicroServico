package com.pucrs.acmepolling.infrastructure.persistence.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.pucrs.acmepolling.infrastructure.persistence.entity.VotoEntity;

public interface VotoRepository extends JpaRepository<VotoEntity, Long> {
}
