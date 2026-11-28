package com.klu.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.klu.entity.Settlement;

public interface SettlementRepository extends JpaRepository<Settlement, Long> {

}