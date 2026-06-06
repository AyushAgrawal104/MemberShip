package com.example.demo.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.demo.entity.TierRuleConfig;

public interface TierRuleConfigRepository extends JpaRepository<TierRuleConfig, Long> {
	List<TierRuleConfig> findByTierId(Long tierId);
}
