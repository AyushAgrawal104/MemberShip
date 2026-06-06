package com.example.demo.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.demo.entity.TierBenefit;

public interface TierBenefitRepository extends JpaRepository<TierBenefit, Long> {
	List<TierBenefit> findByTierId(Long tierId);
}
