package com.example.demo.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.demo.entity.MembershipOffering;

public interface MembershipOfferingRepository extends JpaRepository<MembershipOffering, Long> {
	List<MembershipOffering> findByActiveTrue();
}
