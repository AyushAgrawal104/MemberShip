package com.example.demo.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.demo.entity.MembershipTier;

public interface MembershipTierRepository extends JpaRepository<MembershipTier, Long> {
	Optional<MembershipTier> findByName(String name);
	Optional<MembershipTier> findByRank(int rank);
}
