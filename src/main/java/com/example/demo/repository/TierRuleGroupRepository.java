package com.example.demo.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.demo.entity.TierRuleGroup;

public interface TierRuleGroupRepository extends JpaRepository<TierRuleGroup, Long> {
	Optional<TierRuleGroup> findByTierId(Long tierId);
}
